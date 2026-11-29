package com.evgrid.common.dto;

import com.evgrid.common.model.enums.ChargingPriority;
import com.evgrid.common.model.enums.SessionStatus;
import java.time.Instant;

public class SessionResponse {
    private String sessionId;
    private String userId;
    private String vehicleId;
    private String stationId;
    private String connectorId;
    private String gridZoneId;
    private Instant startTime;
    private Instant endTime;
    private double currentSocPercent;
    private double targetSocPercent;
    private double batteryCapacityKwh;
    private double allocatedPowerKw;
    private double energyDeliveredKwh;
    private double currentTariffPerKwh;
    private double totalCost;
    private SessionStatus status;
    private ChargingPriority priority;
    private String throttlingNotice;

    public SessionResponse() {}

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getConnectorId() { return connectorId; }
    public void setConnectorId(String connectorId) { this.connectorId = connectorId; }

    public String getGridZoneId() { return gridZoneId; }
    public void setGridZoneId(String gridZoneId) { this.gridZoneId = gridZoneId; }

    public Instant getStartTime() { return startTime; }
    public void setStartTime(Instant startTime) { this.startTime = startTime; }

    public Instant getEndTime() { return endTime; }
    public void setEndTime(Instant endTime) { this.endTime = endTime; }

    public double getCurrentSocPercent() { return currentSocPercent; }
    public void setCurrentSocPercent(double currentSocPercent) { this.currentSocPercent = currentSocPercent; }

    public double getTargetSocPercent() { return targetSocPercent; }
    public void setTargetSocPercent(double targetSocPercent) { this.targetSocPercent = targetSocPercent; }

    public double getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public void setBatteryCapacityKwh(double batteryCapacityKwh) { this.batteryCapacityKwh = batteryCapacityKwh; }

    public double getAllocatedPowerKw() { return allocatedPowerKw; }
    public void setAllocatedPowerKw(double allocatedPowerKw) { this.allocatedPowerKw = allocatedPowerKw; }

    public double getEnergyDeliveredKwh() { return energyDeliveredKwh; }
    public void setEnergyDeliveredKwh(double energyDeliveredKwh) { this.energyDeliveredKwh = energyDeliveredKwh; }

    public double getCurrentTariffPerKwh() { return currentTariffPerKwh; }
    public void setCurrentTariffPerKwh(double currentTariffPerKwh) { this.currentTariffPerKwh = currentTariffPerKwh; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }

    public ChargingPriority getPriority() { return priority; }
    public void setPriority(ChargingPriority priority) { this.priority = priority; }

    public String getThrottlingNotice() { return throttlingNotice; }
    public void setThrottlingNotice(String throttlingNotice) { this.throttlingNotice = throttlingNotice; }
}
