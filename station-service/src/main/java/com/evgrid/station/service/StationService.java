package com.evgrid.station.service;

import com.evgrid.common.dto.ConnectorDto;
import com.evgrid.common.dto.MeterTelemetryDto;
import com.evgrid.common.dto.StationDto;
import com.evgrid.common.model.enums.StationStatus;
import com.evgrid.station.entity.ConnectorEntity;
import com.evgrid.station.entity.StationEntity;
import com.evgrid.station.repository.ConnectorRepository;
import com.evgrid.station.repository.StationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StationService {
    private static final Logger log = LoggerFactory.getLogger(StationService.class);

    private final StationRepository stationRepository;
    private final ConnectorRepository connectorRepository;

    public StationService(StationRepository stationRepository, ConnectorRepository connectorRepository) {
        this.stationRepository = stationRepository;
        this.connectorRepository = connectorRepository;
    }

    public List<StationDto> getAllStations(String gridZoneId, StationStatus status) {
        List<StationEntity> entities;
        if (gridZoneId != null && !gridZoneId.isBlank()) {
            entities = stationRepository.findByGridZoneId(gridZoneId);
        } else if (status != null) {
            entities = stationRepository.findByStatus(status);
        } else {
            entities = stationRepository.findAll();
        }
        return entities.stream().map(this::toDto).collect(Collectors.toList());
    }

    public Optional<StationDto> getStationById(String stationId) {
        return stationRepository.findById(stationId).map(this::toDto);
    }

    @Transactional
    public StationDto registerStation(StationDto dto) {
        StationEntity entity = new StationEntity(
                dto.getStationId(),
                dto.getStationName(),
                dto.getHubId(),
                dto.getGridZoneId(),
                dto.getMaxStationPowerKw(),
                0.0,
                dto.getStatus() != null ? dto.getStatus() : StationStatus.AVAILABLE,
                dto.getLatitude(),
                dto.getLongitude(),
                dto.getOcppProtocolVersion() != null ? dto.getOcppProtocolVersion() : "OCPP-2.0.1"
        );

        if (dto.getConnectors() != null) {
            for (ConnectorDto connDto : dto.getConnectors()) {
                ConnectorEntity connEntity = new ConnectorEntity(
                        connDto.getConnectorId(),
                        connDto.getConnectorNumber(),
                        connDto.getType(),
                        connDto.getMaxPowerKw(),
                        connDto.getStatus() != null ? connDto.getStatus() : StationStatus.AVAILABLE
                );
                entity.addConnector(connEntity);
            }
        }

        StationEntity saved = stationRepository.save(entity);
        log.info("Registered new charging station: {} in zone: {}", saved.getStationId(), saved.getGridZoneId());
        return toDto(saved);
    }

    @Transactional
    public boolean updateHeartbeat(String stationId) {
        Optional<StationEntity> opt = stationRepository.findById(stationId);
        if (opt.isPresent()) {
            StationEntity station = opt.get();
            station.setLastHeartbeat(Instant.now());
            if (station.getStatus() == StationStatus.OFFLINE) {
                station.setStatus(StationStatus.AVAILABLE);
            }
            stationRepository.save(station);
            return true;
        }
        return false;
    }

    @Transactional
    public boolean applyLoadLimit(String connectorId, double allocatedKw, String reason) {
        Optional<ConnectorEntity> opt = connectorRepository.findById(connectorId);
        if (opt.isPresent()) {
            ConnectorEntity conn = opt.get();
            conn.setAllocatedPowerKw(allocatedKw);
            if (conn.getCurrentPowerKw() > allocatedKw) {
                conn.setCurrentPowerKw(allocatedKw);
            }
            connectorRepository.save(conn);
            log.info("OCPP Actuation -> Connector {} power limit set to {} kW. Reason: {}", connectorId, allocatedKw, reason);
            recalculateStationPower(conn.getStation().getStationId());
            return true;
        }
        return false;
    }

    @Transactional
    public boolean updateConnectorSession(String connectorId, StationStatus status, String sessionId, Double initialPowerKw) {
        Optional<ConnectorEntity> opt = connectorRepository.findById(connectorId);
        if (opt.isPresent()) {
            ConnectorEntity conn = opt.get();
            conn.setStatus(status);
            conn.setCurrentSessionId(sessionId);
            if (initialPowerKw != null) {
                conn.setCurrentPowerKw(initialPowerKw);
            } else if (status == StationStatus.AVAILABLE) {
                conn.setCurrentPowerKw(0.0);
                conn.setAllocatedPowerKw(conn.getMaxPowerKw());
            }
            connectorRepository.save(conn);
            recalculateStationPower(conn.getStation().getStationId());
            return true;
        }
        return false;
    }

    @Transactional
    public boolean processTelemetry(MeterTelemetryDto telemetry) {
        Optional<ConnectorEntity> opt = connectorRepository.findById(telemetry.getConnectorId());
        if (opt.isPresent()) {
            ConnectorEntity conn = opt.get();
            conn.setCurrentPowerKw(telemetry.getActivePowerKw());
            connectorRepository.save(conn);
            recalculateStationPower(conn.getStation().getStationId());
            return true;
        }
        return false;
    }

    @Transactional
    public void recalculateStationPower(String stationId) {
        Optional<StationEntity> opt = stationRepository.findById(stationId);
        if (opt.isPresent()) {
            StationEntity station = opt.get();
            double totalKw = 0.0;
            boolean anyCharging = false;
            for (ConnectorEntity conn : station.getConnectors()) {
                totalKw += conn.getCurrentPowerKw();
                if (conn.getStatus() == StationStatus.CHARGING) {
                    anyCharging = true;
                }
            }
            station.setCurrentActivePowerKw(totalKw);
            if (anyCharging) {
                station.setStatus(StationStatus.CHARGING);
            } else if (station.getStatus() == StationStatus.CHARGING) {
                station.setStatus(StationStatus.AVAILABLE);
            }
            stationRepository.save(station);
        }
    }

    public double getZoneTotalActivePower(String gridZoneId) {
        Double total = stationRepository.calculateTotalActivePowerByZone(gridZoneId);
        return total != null ? total : 0.0;
    }

    public StationDto toDto(StationEntity entity) {
        List<ConnectorDto> connectors = entity.getConnectors().stream()
                .map(c -> new ConnectorDto(
                        c.getConnectorId(),
                        c.getConnectorNumber(),
                        c.getType(),
                        c.getMaxPowerKw(),
                        c.getCurrentPowerKw(),
                        c.getAllocatedPowerKw(),
                        c.getStatus(),
                        c.getCurrentSessionId()
                ))
                .collect(Collectors.toList());

        return new StationDto(
                entity.getStationId(),
                entity.getStationName(),
                entity.getHubId(),
                entity.getGridZoneId(),
                entity.getMaxStationPowerKw(),
                entity.getCurrentActivePowerKw(),
                entity.getStatus(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getOcppProtocolVersion(),
                connectors
        );
    }
}
