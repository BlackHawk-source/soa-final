package com.evgrid.user.entity;

import com.evgrid.common.model.enums.ConnectorType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class VehicleEntity {
    @Id
    private String vehicleId;

    private String make;
    private String model;
    private String licensePlate;
    private double batteryCapacityKwh;
    private double maxAcChargingRateKw;
    private double maxDcChargingRateKw;

    @Enumerated(EnumType.STRING)
    private ConnectorType preferredConnector;

    private boolean v2gEnabled;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private UserEntity user;

    public VehicleEntity() {}

    public VehicleEntity(String vehicleId, String make, String model, String licensePlate,
                         double batteryCapacityKwh, double maxAcChargingRateKw,
                         double maxDcChargingRateKw, ConnectorType preferredConnector, boolean v2gEnabled) {
        this.vehicleId = vehicleId;
        this.make = make;
        this.model = model;
        this.licensePlate = licensePlate;
        this.batteryCapacityKwh = batteryCapacityKwh;
        this.maxAcChargingRateKw = maxAcChargingRateKw;
        this.maxDcChargingRateKw = maxDcChargingRateKw;
        this.preferredConnector = preferredConnector;
        this.v2gEnabled = v2gEnabled;
    }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public double getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public void setBatteryCapacityKwh(double batteryCapacityKwh) { this.batteryCapacityKwh = batteryCapacityKwh; }

    public double getMaxAcChargingRateKw() { return maxAcChargingRateKw; }
    public void setMaxAcChargingRateKw(double maxAcChargingRateKw) { this.maxAcChargingRateKw = maxAcChargingRateKw; }

    public double getMaxDcChargingRateKw() { return maxDcChargingRateKw; }
    public void setMaxDcChargingRateKw(double maxDcChargingRateKw) { this.maxDcChargingRateKw = maxDcChargingRateKw; }

    public ConnectorType getPreferredConnector() { return preferredConnector; }
    public void setPreferredConnector(ConnectorType preferredConnector) { this.preferredConnector = preferredConnector; }

    public boolean isV2gEnabled() { return v2gEnabled; }
    public void setV2gEnabled(boolean v2gEnabled) { this.v2gEnabled = v2gEnabled; }

    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }
}
