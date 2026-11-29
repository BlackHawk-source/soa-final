package com.evgrid.common.dto;

public class LoadAllocationDto {
    private String sessionId;
    private String stationId;
    private String connectorId;
    private double requestedKw;
    private double allocatedKw;
    private double currentSocPercent;
    private boolean throttled;
    private String reason;

    public LoadAllocationDto() {}

    public LoadAllocationDto(String sessionId, String stationId, String connectorId,
                             double requestedKw, double allocatedKw, double currentSocPercent,
                             boolean throttled, String reason) {
        this.sessionId = sessionId;
        this.stationId = stationId;
        this.connectorId = connectorId;
        this.requestedKw = requestedKw;
        this.allocatedKw = allocatedKw;
        this.currentSocPercent = currentSocPercent;
        this.throttled = throttled;
        this.reason = reason;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getConnectorId() { return connectorId; }
    public void setConnectorId(String connectorId) { this.connectorId = connectorId; }

    public double getRequestedKw() { return requestedKw; }
    public void setRequestedKw(double requestedKw) { this.requestedKw = requestedKw; }

    public double getAllocatedKw() { return allocatedKw; }
    public void setAllocatedKw(double allocatedKw) { this.allocatedKw = allocatedKw; }

    public double getCurrentSocPercent() { return currentSocPercent; }
    public void setCurrentSocPercent(double currentSocPercent) { this.currentSocPercent = currentSocPercent; }

    public boolean isThrottled() { return throttled; }
    public void setThrottled(boolean throttled) { this.throttled = throttled; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
