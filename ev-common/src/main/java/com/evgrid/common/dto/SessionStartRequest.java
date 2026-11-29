package com.evgrid.common.dto;

import com.evgrid.common.model.enums.ChargingPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SessionStartRequest {
    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Vehicle ID is required")
    private String vehicleId;

    @NotBlank(message = "Station ID is required")
    private String stationId;

    @NotBlank(message = "Connector ID is required")
    private String connectorId;

    private double currentSocPercent;
    private double targetSocPercent = 80.0;
    private double batteryCapacityKwh = 60.0;
    private ChargingPriority priority = ChargingPriority.NORMAL;
    private Integer targetDepartureMinutes;

    public SessionStartRequest() {}

    public SessionStartRequest(String userId, String vehicleId, String stationId, String connectorId,
                               double currentSocPercent, double targetSocPercent, double batteryCapacityKwh,
                               ChargingPriority priority, Integer targetDepartureMinutes) {
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.stationId = stationId;
        this.connectorId = connectorId;
        this.currentSocPercent = currentSocPercent;
        this.targetSocPercent = targetSocPercent;
        this.batteryCapacityKwh = batteryCapacityKwh;
        this.priority = priority != null ? priority : ChargingPriority.NORMAL;
        this.targetDepartureMinutes = targetDepartureMinutes;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getConnectorId() { return connectorId; }
    public void setConnectorId(String connectorId) { this.connectorId = connectorId; }

    public double getCurrentSocPercent() { return currentSocPercent; }
    public void setCurrentSocPercent(double currentSocPercent) { this.currentSocPercent = currentSocPercent; }

    public double getTargetSocPercent() { return targetSocPercent; }
    public void setTargetSocPercent(double targetSocPercent) { this.targetSocPercent = targetSocPercent; }

    public double getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public void setBatteryCapacityKwh(double batteryCapacityKwh) { this.batteryCapacityKwh = batteryCapacityKwh; }

    public ChargingPriority getPriority() { return priority; }
    public void setPriority(ChargingPriority priority) { this.priority = priority; }

    public Integer getTargetDepartureMinutes() { return targetDepartureMinutes; }
    public void setTargetDepartureMinutes(Integer targetDepartureMinutes) { this.targetDepartureMinutes = targetDepartureMinutes; }
}
