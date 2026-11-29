package com.evgrid.common.dto;

import com.evgrid.common.model.enums.ConnectorType;
import com.evgrid.common.model.enums.StationStatus;

public class ConnectorDto {
    private String connectorId;
    private int connectorNumber;
    private ConnectorType type;
    private double maxPowerKw;
    private double currentPowerKw;
    private double allocatedPowerKw;
    private StationStatus status;
    private String currentSessionId;

    public ConnectorDto() {}

    public ConnectorDto(String connectorId, int connectorNumber, ConnectorType type,
                        double maxPowerKw, double currentPowerKw, double allocatedPowerKw,
                        StationStatus status, String currentSessionId) {
        this.connectorId = connectorId;
        this.connectorNumber = connectorNumber;
        this.type = type;
        this.maxPowerKw = maxPowerKw;
        this.currentPowerKw = currentPowerKw;
        this.allocatedPowerKw = allocatedPowerKw;
        this.status = status;
        this.currentSessionId = currentSessionId;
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
}
