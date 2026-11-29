package com.evgrid.grid.service;

import com.evgrid.common.dto.*;
import com.evgrid.common.model.enums.ChargingPriority;
import com.evgrid.common.model.enums.GridZoneStatus;
import com.evgrid.common.model.enums.LoadBalancingStrategy;
import com.evgrid.grid.entity.GridZoneEntity;
import com.evgrid.grid.repository.GridZoneRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GridService {
    private static final Logger log = LoggerFactory.getLogger(GridService.class);

    private final GridZoneRepository zoneRepository;
    private final RestTemplate restTemplate;

    @Value("${station-service.url:http://localhost:8081}")
    private String stationServiceUrl;

    public GridService(GridZoneRepository zoneRepository, RestTemplate restTemplate) {
        this.zoneRepository = zoneRepository;
        this.restTemplate = restTemplate;
    }

    public List<GridLoadDto> getAllZones() {
        return zoneRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public Optional<GridLoadDto> getZoneById(String zoneId) {
        return zoneRepository.findById(zoneId).map(this::toDto);
    }

    @Transactional
    public GridBalancingInstructionDto calculateAndApplyLoadBalancing(
            String zoneId,
            List<SessionResponse> activeSessions,
            LoadBalancingStrategy strategy) {

        GridZoneEntity zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("Grid Zone not found: " + zoneId));

        if (strategy == null) {
            strategy = LoadBalancingStrategy.DYNAMIC_PROPORTIONAL;
        }

        // Available EV Capacity = Substation safe limit + Solar injection - Municipal Base Load
        double availableEvCapacityKw = Math.max(0.0, zone.getEffectiveCapacityKw() - zone.getBaseLoadKw());

        GridBalancingInstructionDto instruction = new GridBalancingInstructionDto();
        instruction.setZoneId(zoneId);
        instruction.setCalculatedAt(Instant.now());
        instruction.setStrategy(strategy);
        instruction.setAvailableEvCapacityKw(availableEvCapacityKw);

        if (activeSessions == null || activeSessions.isEmpty()) {
            zone.setEvChargingLoadKw(0.0);
            updateZoneStatusAndTariff(zone);
            zoneRepository.save(zone);

            instruction.setRequestedTotalEvKw(0.0);
            instruction.setAllocatedTotalEvKw(0.0);
            instruction.setCurtailmentRatio(0.0);
            instruction.setGridStatus(zone.getStatus());
            instruction.setDispatchMessage("No active EV charging sessions in zone " + zoneId);
            return instruction;
        }

        double requestedTotalKw = activeSessions.stream()
                .mapToDouble(s -> s.getAllocatedPowerKw() > 0 ? s.getAllocatedPowerKw() : 50.0)
                .sum();
        instruction.setRequestedTotalEvKw(requestedTotalKw);

        List<LoadAllocationDto> allocations = new ArrayList<>();
        double allocatedTotalKw = 0.0;

        if (requestedTotalKw <= availableEvCapacityKw) {
            // No throttling required!
            for (SessionResponse s : activeSessions) {
                double kw = s.getAllocatedPowerKw() > 0 ? s.getAllocatedPowerKw() : 50.0;
                allocations.add(new LoadAllocationDto(
                        s.getSessionId(),
                        s.getStationId(),
                        s.getConnectorId(),
                        kw,
                        kw,
                        s.getCurrentSocPercent(),
                        false,
                        "Full grid capacity available"
                ));
                allocatedTotalKw += kw;
            }
            instruction.setCurtailmentRatio(0.0);
            instruction.setDispatchMessage("Normal operations: full power granted to all " + activeSessions.size() + " active EVs.");
        } else {
            // Grid congestion detected! Run Dynamic Load Management algorithm
            log.warn("GRID CONGESTION in {}: Requested {} kW exceeds available {} kW. Executing {} DLM algorithm.",
                    zoneId, requestedTotalKw, availableEvCapacityKw, strategy);

            allocations = executeDlmOptimization(zone, activeSessions, availableEvCapacityKw, strategy);
            allocatedTotalKw = allocations.stream().mapToDouble(LoadAllocationDto::getAllocatedKw).sum();
            double curtailment = (requestedTotalKw - allocatedTotalKw) / requestedTotalKw;
            instruction.setCurtailmentRatio(Math.round(curtailment * 1000.0) / 1000.0);
            instruction.setDispatchMessage(String.format("Smart DLM Active: Shaved %.1f kW (%.1f%% curtailment) across %d EVs to prevent transformer burnout.",
                    requestedTotalKw - allocatedTotalKw, curtailment * 100, activeSessions.size()));
        }

        instruction.setAllocations(allocations);
        instruction.setAllocatedTotalEvKw(Math.round(allocatedTotalKw * 10.0) / 10.0);

        // Update zone live metrics
        zone.setEvChargingLoadKw(instruction.getAllocatedTotalEvKw());
        updateZoneStatusAndTariff(zone);
        zoneRepository.save(zone);

        instruction.setGridStatus(zone.getStatus());

        // Dispatch setpoints to Station Service
        dispatchAllocationsToStations(allocations);

        return instruction;
    }

    private List<LoadAllocationDto> executeDlmOptimization(
            GridZoneEntity zone,
            List<SessionResponse> sessions,
            double availableKw,
            LoadBalancingStrategy strategy) {

        List<LoadAllocationDto> results = new ArrayList<>();
        int count = sessions.size();
        if (count == 0) return results;

        final double minSafeKw = 7.4; // guaranteed baseline per vehicle so charge continues
        double totalMinKw = minSafeKw * count;

        if (availableKw < totalMinKw) {
            // Severe emergency: curtail completely or divide available equally
            double emergencyPerEv = Math.max(3.7, availableKw / count);
            for (SessionResponse s : sessions) {
                double requested = s.getAllocatedPowerKw() > 0 ? s.getAllocatedPowerKw() : 50.0;
                results.add(new LoadAllocationDto(
                        s.getSessionId(),
                        s.getStationId(),
                        s.getConnectorId(),
                        requested,
                        Math.round(emergencyPerEv * 10.0) / 10.0,
                        s.getCurrentSocPercent(),
                        true,
                        "EMERGENCY CURTAILMENT: Substation operating at critical limit"
                ));
            }
            return results;
        }

        double surplusCapacityKw = availableKw - totalMinKw;

        // Calculate weights according to strategy
        Map<String, Double> sessionWeights = new HashMap<>();
        double totalWeight = 0.0;

        for (SessionResponse s : sessions) {
            double priorityMult = s.getPriority() != null ? s.getPriority().getWeight() : ChargingPriority.NORMAL.getWeight();
            double soc = s.getCurrentSocPercent();

            // Lower SOC gets urgency boost, higher SOC (>80%) tapers naturally
            double socWeight;
            if (soc < 30.0) {
                socWeight = 1.4;
            } else if (soc < 65.0) {
                socWeight = 1.1;
            } else if (soc < 85.0) {
                socWeight = 0.8;
            } else {
                socWeight = 0.5; // Li-ion saturation phase
            }

            double w;
            if (strategy == LoadBalancingStrategy.EQUAL_SHARE) {
                w = 1.0;
            } else if (strategy == LoadBalancingStrategy.SOC_PRIORITY) {
                w = socWeight;
            } else {
                // DYNAMIC_PROPORTIONAL
                w = priorityMult * socWeight;
            }

            sessionWeights.put(s.getSessionId(), w);
            totalWeight += w;
        }

        for (SessionResponse s : sessions) {
            double requested = s.getAllocatedPowerKw() > 0 ? s.getAllocatedPowerKw() : 50.0;
            double weight = sessionWeights.get(s.getSessionId());
            double shareOfSurplus = totalWeight > 0 ? (weight / totalWeight) * surplusCapacityKw : 0.0;
            double allocated = Math.min(requested, minSafeKw + shareOfSurplus);

            boolean throttled = allocated < (requested - 0.5);
            String reason = throttled
                    ? String.format("Throttled by DLM: Feeder protection (Priority: %s, SOC: %.0f%%)", s.getPriority(), s.getCurrentSocPercent())
                    : "Optimal power granted";

            results.add(new LoadAllocationDto(
                    s.getSessionId(),
                    s.getStationId(),
                    s.getConnectorId(),
                    requested,
                    Math.round(allocated * 10.0) / 10.0,
                    s.getCurrentSocPercent(),
                    throttled,
                    reason
            ));
        }

        return results;
    }

    private void dispatchAllocationsToStations(List<LoadAllocationDto> allocations) {
        for (LoadAllocationDto alloc : allocations) {
            try {
                String url = stationServiceUrl + "/api/stations/connectors/" + alloc.getConnectorId() + "/allocate-limit";
                Map<String, Object> req = Map.of(
                        "allocatedKw", alloc.getAllocatedKw(),
                        "reason", alloc.getReason()
                );
                restTemplate.postForObject(url, req, ApiResponse.class);
            } catch (Exception ex) {
                log.warn("Failed to notify station-service for connector {}: {}", alloc.getConnectorId(), ex.getMessage());
            }
        }
    }

    @Transactional
    public GridLoadDto simulateDemand(String zoneId, Double baseLoadKw, Double solarGenerationKw) {
        GridZoneEntity zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("Zone not found: " + zoneId));

        if (baseLoadKw != null) {
            zone.setBaseLoadKw(baseLoadKw);
        }
        if (solarGenerationKw != null) {
            zone.setSolarGenerationKw(solarGenerationKw);
        }

        updateZoneStatusAndTariff(zone);
        GridZoneEntity saved = zoneRepository.save(zone);
        log.info("Simulated Grid Update for {}: BaseLoad={} kW, Solar={} kW, Health={}",
                zoneId, saved.getBaseLoadKw(), saved.getSolarGenerationKw(), saved.getStatus());
        return toDto(saved);
    }

    private void updateZoneStatusAndTariff(GridZoneEntity zone) {
        double util = zone.getUtilizationPercent();
        if (util < 75.0) {
            zone.setStatus(GridZoneStatus.NORMAL);
            zone.setDynamicTariffPerKwh(zone.getBaseTariffPerKwh());
        } else if (util < 90.0) {
            zone.setStatus(GridZoneStatus.ELEVATED);
            // Congestion surcharge +25%
            zone.setDynamicTariffPerKwh(Math.round(zone.getBaseTariffPerKwh() * 1.25 * 100.0) / 100.0);
        } else if (util < 98.0) {
            zone.setStatus(GridZoneStatus.CRITICAL);
            // Critical peak pricing +65%
            zone.setDynamicTariffPerKwh(Math.round(zone.getBaseTariffPerKwh() * 1.65 * 100.0) / 100.0);
        } else {
            zone.setStatus(GridZoneStatus.EMERGENCY_CURTAILMENT);
            // Emergency pricing +150%
            zone.setDynamicTariffPerKwh(Math.round(zone.getBaseTariffPerKwh() * 2.50 * 100.0) / 100.0);
        }
        zone.setLastUpdated(Instant.now());
    }

    public GridLoadDto toDto(GridZoneEntity entity) {
        GridLoadDto dto = new GridLoadDto();
        dto.setZoneId(entity.getZoneId());
        dto.setZoneName(entity.getZoneName());
        dto.setTransformerCapacityKw(entity.getTransformerCapacityKw());
        dto.setBaseLoadKw(entity.getBaseLoadKw());
        dto.setEvChargingLoadKw(entity.getEvChargingLoadKw());
        dto.setSolarGenerationKw(entity.getSolarGenerationKw());
        dto.setTotalDemandKw(entity.getTotalDemandKw());
        dto.setHeadroomKw(Math.round(entity.getHeadroomKw() * 10.0) / 10.0);
        dto.setUtilizationPercent(Math.round(entity.getUtilizationPercent() * 10.0) / 10.0);
        dto.setStatus(entity.getStatus());
        dto.setDynamicTariffPerKwh(entity.getDynamicTariffPerKwh());
        dto.setLastUpdated(entity.getLastUpdated());
        return dto;
    }
}
