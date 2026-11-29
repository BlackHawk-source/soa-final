package com.evgrid.session.service;

import com.evgrid.common.dto.*;
import com.evgrid.common.model.enums.ChargingPriority;
import com.evgrid.common.model.enums.SessionStatus;
import com.evgrid.common.model.enums.StationStatus;
import com.evgrid.session.entity.ChargingSessionEntity;
import com.evgrid.session.entity.MeterReadingEntity;
import com.evgrid.session.repository.ChargingSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SessionService {
    private static final Logger log = LoggerFactory.getLogger(SessionService.class);

    private final ChargingSessionRepository sessionRepository;
    private final RestTemplate restTemplate;

    @Value("${station-service.url:http://localhost:8081}")
    private String stationServiceUrl;

    @Value("${grid-service.url:http://localhost:8082}")
    private String gridServiceUrl;

    public SessionService(ChargingSessionRepository sessionRepository, RestTemplate restTemplate) {
        this.sessionRepository = sessionRepository;
        this.restTemplate = restTemplate;
    }

    public List<SessionResponse> getActiveSessions(String gridZoneId) {
        List<SessionStatus> activeStatuses = List.of(SessionStatus.INITIATED, SessionStatus.CHARGING, SessionStatus.THROTTLED);
        List<ChargingSessionEntity> list;
        if (gridZoneId != null && !gridZoneId.isBlank()) {
            list = sessionRepository.findByGridZoneIdAndStatusIn(gridZoneId, activeStatuses);
        } else {
            list = sessionRepository.findByStatusIn(activeStatuses);
        }
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public Optional<SessionResponse> getSessionById(String sessionId) {
        return sessionRepository.findById(sessionId).map(this::toResponse);
    }

    public List<SessionResponse> getSessionsByUserId(String userId) {
        return sessionRepository.findByUserId(userId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public SessionResponse startSession(SessionStartRequest req) {
        String sessionId = "SESS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 1. Fetch station details to get grid zone
        String gridZoneId = "ZONE-NORTH-01"; // default fallback
        try {
            ResponseEntity<ApiResponse<StationDto>> stationResp = restTemplate.exchange(
                    stationServiceUrl + "/api/stations/" + req.getStationId(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<StationDto>>() {}
            );
            if (stationResp.getBody() != null && stationResp.getBody().getData() != null) {
                gridZoneId = stationResp.getBody().getData().getGridZoneId();
            }
        } catch (Exception e) {
            log.warn("Could not query station-service, using default zone: {}", e.getMessage());
        }

        // 2. Fetch current tariff from grid-service
        double tariff = 0.25;
        try {
            ResponseEntity<ApiResponse<GridLoadDto>> zoneResp = restTemplate.exchange(
                    gridServiceUrl + "/api/grid/zones/" + gridZoneId,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<GridLoadDto>>() {}
            );
            if (zoneResp.getBody() != null && zoneResp.getBody().getData() != null) {
                tariff = zoneResp.getBody().getData().getDynamicTariffPerKwh();
            }
        } catch (Exception e) {
            log.warn("Could not query grid-service tariff, using default: {}", e.getMessage());
        }

        ChargingSessionEntity entity = new ChargingSessionEntity(
                sessionId,
                req.getUserId(),
                req.getVehicleId(),
                req.getStationId(),
                req.getConnectorId(),
                gridZoneId,
                req.getCurrentSocPercent(),
                req.getTargetSocPercent() > 0 ? req.getTargetSocPercent() : 80.0,
                req.getBatteryCapacityKwh() > 0 ? req.getBatteryCapacityKwh() : 60.0,
                req.getPriority() != null ? req.getPriority() : ChargingPriority.NORMAL
        );
        entity.setStatus(SessionStatus.CHARGING);
        entity.setCurrentTariffPerKwh(tariff);
        entity.setAllocatedPowerKw(50.0); // nominal default before DLM run

        ChargingSessionEntity saved = sessionRepository.save(entity);

        // 3. Notify station-service that connector is now CHARGING
        try {
            Map<String, Object> connStateReq = Map.of(
                    "status", StationStatus.CHARGING.name(),
                    "sessionId", sessionId,
                    "initialPowerKw", 50.0
            );
            restTemplate.postForObject(stationServiceUrl + "/api/stations/connectors/" + req.getConnectorId() + "/session-state", connStateReq, ApiResponse.class);
        } catch (Exception e) {
            log.warn("Failed to notify station-service connector state: {}", e.getMessage());
        }

        // 4. Trigger Dynamic Load Balancing in Grid Service
        triggerGridBalancing(gridZoneId);

        log.info("Started EV Charging Session: {} for vehicle: {} on connector: {} in zone: {}",
                sessionId, req.getVehicleId(), req.getConnectorId(), gridZoneId);

        return toResponse(saved);
    }

    @Transactional
    public Optional<SessionResponse> stopSession(String sessionId) {
        Optional<ChargingSessionEntity> opt = sessionRepository.findById(sessionId);
        if (opt.isEmpty()) return Optional.empty();

        ChargingSessionEntity session = opt.get();
        if (session.getStatus() == SessionStatus.COMPLETED) {
            return Optional.of(toResponse(session));
        }

        session.setStatus(SessionStatus.COMPLETED);
        session.setEndTime(Instant.now());
        session.setAllocatedPowerKw(0.0);
        ChargingSessionEntity saved = sessionRepository.save(session);

        // Notify station-service
        try {
            Map<String, Object> connStateReq = Map.of(
                    "status", StationStatus.AVAILABLE.name(),
                    "sessionId", "",
                    "initialPowerKw", 0.0
            );
            restTemplate.postForObject(stationServiceUrl + "/api/stations/connectors/" + session.getConnectorId() + "/session-state", connStateReq, ApiResponse.class);
        } catch (Exception e) {
            log.warn("Failed to notify station-service of connector release: {}", e.getMessage());
        }

        // Rebalance grid with released capacity
        triggerGridBalancing(session.getGridZoneId());

        log.info("Completed EV Charging Session: {}. Total Energy: {} kWh, Cost: ${}",
                sessionId, saved.getEnergyDeliveredKwh(), saved.getTotalCost());

        return Optional.of(toResponse(saved));
    }

    @Transactional
    public boolean processMeterReading(MeterTelemetryDto dto) {
        Optional<ChargingSessionEntity> opt = sessionRepository.findById(dto.getSessionId());
        if (opt.isEmpty()) return false;

        ChargingSessionEntity session = opt.get();
        if (session.getStatus() == SessionStatus.COMPLETED) return false;

        session.setAllocatedPowerKw(dto.getActivePowerKw());
        session.setEnergyDeliveredKwh(dto.getTotalEnergyDeliveredKwh());
        session.setCurrentSocPercent(dto.getCurrentSocPercent());
        session.setTotalCost(Math.round(dto.getTotalEnergyDeliveredKwh() * session.getCurrentTariffPerKwh() * 100.0) / 100.0);

        MeterReadingEntity reading = new MeterReadingEntity(
                dto.getActivePowerKw(),
                dto.getVoltageV(),
                dto.getCurrentA(),
                dto.getTotalEnergyDeliveredKwh(),
                dto.getCurrentSocPercent()
        );
        session.addMeterReading(reading);

        if (session.getCurrentSocPercent() >= session.getTargetSocPercent()) {
            log.info("Vehicle reached target SOC ({}%). Auto-completing session {}.", session.getTargetSocPercent(), session.getSessionId());
            stopSession(session.getSessionId());
        } else {
            sessionRepository.save(session);
        }

        return true;
    }

    public void triggerGridBalancing(String gridZoneId) {
        try {
            List<SessionResponse> active = getActiveSessions(gridZoneId);
            String url = gridServiceUrl + "/api/grid/balance/" + gridZoneId;
            restTemplate.postForObject(url, active, ApiResponse.class);
        } catch (Exception e) {
            log.warn("Failed to trigger grid balancing for zone {}: {}", gridZoneId, e.getMessage());
        }
    }

    // Background simulation ticker: advances SOC and energy delivery every 5 seconds for active sessions
    @Scheduled(fixedRate = 5000)
    @Transactional
    public void simulateActiveChargingProgress() {
        List<ChargingSessionEntity> activeSessions = sessionRepository.findByStatusIn(
                List.of(SessionStatus.CHARGING, SessionStatus.THROTTLED)
        );

        if (activeSessions.isEmpty()) return;

        double deltaHours = 5.0 / 3600.0; // 5 seconds in hours

        for (ChargingSessionEntity s : activeSessions) {
            double powerKw = s.getAllocatedPowerKw();
            if (powerKw <= 0) continue;

            double deltaKwh = powerKw * deltaHours;
            double newDelivered = s.getEnergyDeliveredKwh() + deltaKwh;
            s.setEnergyDeliveredKwh(Math.round(newDelivered * 1000.0) / 1000.0);

            // SOC delta
            double socGain = (deltaKwh / s.getBatteryCapacityKwh()) * 100.0;
            double newSoc = Math.min(100.0, s.getCurrentSocPercent() + socGain);
            s.setCurrentSocPercent(Math.round(newSoc * 10.0) / 10.0);

            // Cost calculation
            s.setTotalCost(Math.round(s.getEnergyDeliveredKwh() * s.getCurrentTariffPerKwh() * 100.0) / 100.0);

            // Ingest meter reading
            MeterReadingEntity reading = new MeterReadingEntity(
                    powerKw,
                    400.0, // standard 400V DC / 3-phase
                    Math.round((powerKw * 1000.0 / 400.0) * 10.0) / 10.0,
                    s.getEnergyDeliveredKwh(),
                    s.getCurrentSocPercent()
            );
            s.addMeterReading(reading);

            // Forward telemetry to station service
            try {
                MeterTelemetryDto telem = new MeterTelemetryDto(
                        s.getSessionId(),
                        s.getStationId(),
                        s.getConnectorId(),
                        powerKw,
                        400.0,
                        reading.getCurrentA(),
                        s.getEnergyDeliveredKwh(),
                        s.getCurrentSocPercent()
                );
                restTemplate.postForObject(stationServiceUrl + "/api/stations/telemetry", telem, ApiResponse.class);
            } catch (Exception ignored) {}

            if (s.getCurrentSocPercent() >= s.getTargetSocPercent()) {
                log.info("Session {} reached target SOC ({}%). Completing.", s.getSessionId(), s.getTargetSocPercent());
                stopSession(s.getSessionId());
            } else {
                sessionRepository.save(s);
            }
        }
    }

    public SessionResponse toResponse(ChargingSessionEntity e) {
        SessionResponse resp = new SessionResponse();
        resp.setSessionId(e.getSessionId());
        resp.setUserId(e.getUserId());
        resp.setVehicleId(e.getVehicleId());
        resp.setStationId(e.getStationId());
        resp.setConnectorId(e.getConnectorId());
        resp.setGridZoneId(e.getGridZoneId());
        resp.setStartTime(e.getStartTime());
        resp.setEndTime(e.getEndTime());
        resp.setCurrentSocPercent(e.getCurrentSocPercent());
        resp.setTargetSocPercent(e.getTargetSocPercent());
        resp.setBatteryCapacityKwh(e.getBatteryCapacityKwh());
        resp.setAllocatedPowerKw(e.getAllocatedPowerKw());
        resp.setEnergyDeliveredKwh(e.getEnergyDeliveredKwh());
        resp.setCurrentTariffPerKwh(e.getCurrentTariffPerKwh());
        resp.setTotalCost(e.getTotalCost());
        resp.setStatus(e.getStatus());
        resp.setPriority(e.getPriority());
        resp.setThrottlingNotice(e.getThrottlingNotice());
        return resp;
    }
}
