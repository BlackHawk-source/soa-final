package com.evgrid.common.dto;

import java.time.Instant;

public class MeterTelemetryDto {
    private String sessionId;
    private String stationId;
    private String connectorId;
    private Instant timestamp;
    private double activePowerKw;
    private double voltageV;
    private double currentA;
    private double totalEnergyDeliveredKwh;
    private double currentSocPercent;

    public MeterTelemetryDto() {
        this.timestamp = Instant.now();
    }

    public MeterTelemetryDto(String sessionId, String stationId, String connectorId,
                             double activePowerKw, double voltageV, double currentA,
                             double totalEnergyDeliveredKwh, double currentSocPercent) {
        this.sessionId = sessionId;
        this.stationId = stationId;
        this.connectorId = connectorId;
        this.timestamp = Instant.now();
        this.activePowerKw = activePowerKw;
        this.voltageV = voltageV;
        this.currentA = currentA;
        this.totalEnergyDeliveredKwh = totalEnergyDeliveredKwh;
        this.currentSocPercent = currentSocPercent;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getConnectorId() { return connectorId; }
    public void setConnectorId(String connectorId) { this.connectorId = connectorId; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public double getActivePowerKw() { return activePowerKw; }
    public void setActivePowerKw(double activePowerKw) { this.activePowerKw = activePowerKw; }

    public double getVoltageV() { return voltageV; }
    public void setVoltageV(double voltageV) { this.voltageV = voltageV; }

    public double getCurrentA() { return currentA; }
    public void setCurrentA(double currentA) { this.currentA = currentA; }

    public double getTotalEnergyDeliveredKwh() { return totalEnergyDeliveredKwh; }
    public void setTotalEnergyDeliveredKwh(double totalEnergyDeliveredKwh) { this.totalEnergyDeliveredKwh = totalEnergyDeliveredKwh; }

    public double getCurrentSocPercent() { return currentSocPercent; }
    public void setCurrentSocPercent(double currentSocPercent) { this.currentSocPercent = currentSocPercent; }
}
