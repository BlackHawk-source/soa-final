package com.evgrid.session.entity;

import com.evgrid.common.model.enums.ChargingPriority;
import com.evgrid.common.model.enums.SessionStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "charging_sessions")
public class ChargingSessionEntity {
    @Id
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

    @Enumerated(EnumType.STRING)
    private SessionStatus status;

    @Enumerated(EnumType.STRING)
    private ChargingPriority priority;

    private String throttlingNotice;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<MeterReadingEntity> meterReadings = new ArrayList<>();

    public ChargingSessionEntity() {
        this.startTime = Instant.now();
        this.status = SessionStatus.INITIATED;
        this.priority = ChargingPriority.NORMAL;
    }

    public ChargingSessionEntity(String sessionId, String userId, String vehicleId,
                                 String stationId, String connectorId, String gridZoneId,
                                 double currentSocPercent, double targetSocPercent,
                                 double batteryCapacityKwh, ChargingPriority priority) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.stationId = stationId;
        this.connectorId = connectorId;
        this.gridZoneId = gridZoneId;
        this.currentSocPercent = currentSocPercent;
        this.targetSocPercent = targetSocPercent;
        this.batteryCapacityKwh = batteryCapacityKwh;
        this.priority = priority != null ? priority : ChargingPriority.NORMAL;
        this.startTime = Instant.now();
        this.status = SessionStatus.INITIATED;
        this.energyDeliveredKwh = 0.0;
        this.totalCost = 0.0;
    }

    public void addMeterReading(MeterReadingEntity reading) {
        meterReadings.add(reading);
        reading.setSession(this);
    }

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

    public List<MeterReadingEntity> getMeterReadings() { return meterReadings; }
    public void setMeterReadings(List<MeterReadingEntity> meterReadings) { this.meterReadings = meterReadings; }
}
