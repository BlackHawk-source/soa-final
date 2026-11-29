package com.evgrid.station.entity;

import com.evgrid.common.model.enums.StationStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "charging_stations")
public class StationEntity {
    @Id
    private String stationId;
    private String stationName;
    private String hubId;
    private String gridZoneId;
    private double maxStationPowerKw;
    private double currentActivePowerKw;

    @Enumerated(EnumType.STRING)
    private StationStatus status;

    private double latitude;
    private double longitude;
    private String ocppProtocolVersion;
    private Instant lastHeartbeat;

    @OneToMany(mappedBy = "station", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ConnectorEntity> connectors = new ArrayList<>();

    public StationEntity() {
        this.status = StationStatus.AVAILABLE;
        this.lastHeartbeat = Instant.now();
    }

    public StationEntity(String stationId, String stationName, String hubId, String gridZoneId,
                         double maxStationPowerKw, double currentActivePowerKw, StationStatus status,
                         double latitude, double longitude, String ocppProtocolVersion) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.hubId = hubId;
        this.gridZoneId = gridZoneId;
        this.maxStationPowerKw = maxStationPowerKw;
        this.currentActivePowerKw = currentActivePowerKw;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
        this.ocppProtocolVersion = ocppProtocolVersion;
        this.lastHeartbeat = Instant.now();
    }

    public void addConnector(ConnectorEntity connector) {
        connectors.add(connector);
        connector.setStation(this);
    }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public String getHubId() { return hubId; }
    public void setHubId(String hubId) { this.hubId = hubId; }

    public String getGridZoneId() { return gridZoneId; }
    public void setGridZoneId(String gridZoneId) { this.gridZoneId = gridZoneId; }

    public double getMaxStationPowerKw() { return maxStationPowerKw; }
    public void setMaxStationPowerKw(double maxStationPowerKw) { this.maxStationPowerKw = maxStationPowerKw; }

    public double getCurrentActivePowerKw() { return currentActivePowerKw; }
    public void setCurrentActivePowerKw(double currentActivePowerKw) { this.currentActivePowerKw = currentActivePowerKw; }

    public StationStatus getStatus() { return status; }
    public void setStatus(StationStatus status) { this.status = status; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getOcppProtocolVersion() { return ocppProtocolVersion; }
    public void setOcppProtocolVersion(String ocppProtocolVersion) { this.ocppProtocolVersion = ocppProtocolVersion; }

    public Instant getLastHeartbeat() { return lastHeartbeat; }
    public void setLastHeartbeat(Instant lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }

    public List<ConnectorEntity> getConnectors() { return connectors; }
    public void setConnectors(List<ConnectorEntity> connectors) { this.connectors = connectors; }
}
