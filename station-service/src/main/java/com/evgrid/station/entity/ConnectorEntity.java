package com.evgrid.station.entity;

import com.evgrid.common.model.enums.ConnectorType;
import com.evgrid.common.model.enums.StationStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "station_connectors")
public class ConnectorEntity {
    @Id
    private String connectorId;

    private int connectorNumber;

    @Enumerated(EnumType.STRING)
    private ConnectorType type;

    private double maxPowerKw;
    private double currentPowerKw;
    private double allocatedPowerKw;

    @Enumerated(EnumType.STRING)
    private StationStatus status;

    private String currentSessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "station_id")
    @JsonIgnore
    private StationEntity station;

    public ConnectorEntity() {
        this.status = StationStatus.AVAILABLE;
    }

    public ConnectorEntity(String connectorId, int connectorNumber, ConnectorType type,
                           double maxPowerKw, StationStatus status) {
        this.connectorId = connectorId;
        this.connectorNumber = connectorNumber;
        this.type = type;
        this.maxPowerKw = maxPowerKw;
        this.allocatedPowerKw = maxPowerKw;
        this.currentPowerKw = 0.0;
        this.status = status;
    }

    public String getConnectorId() { return connectorId; }
    public void setConnectorId(String connectorId) { this.connectorId = connectorId; }

    public int getConnectorNumber() { return connectorNumber; }
    public void setConnectorNumber(int connectorNumber) { this.connectorNumber = connectorNumber; }

    public ConnectorType getType() { return type; }
    public void setType(ConnectorType type) { this.type = type; }

    public double getMaxPowerKw() { return maxPowerKw; }
    public void setMaxPowerKw(double maxPowerKw) { this.maxPowerKw = maxPowerKw; }

    public double getCurrentPowerKw() { return currentPowerKw; }
    public void setCurrentPowerKw(double currentPowerKw) { this.currentPowerKw = currentPowerKw; }

    public double getAllocatedPowerKw() { return allocatedPowerKw; }
    public void setAllocatedPowerKw(double allocatedPowerKw) { this.allocatedPowerKw = allocatedPowerKw; }

    public StationStatus getStatus() { return status; }
    public void setStatus(StationStatus status) { this.status = status; }

    public String getCurrentSessionId() { return currentSessionId; }
    public void setCurrentSessionId(String currentSessionId) { this.currentSessionId = currentSessionId; }

    public StationEntity getStation() { return station; }
    public void setStation(StationEntity station) { this.station = station; }
}
