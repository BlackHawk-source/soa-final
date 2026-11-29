package com.evgrid.session.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "meter_readings")
public class MeterReadingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant timestamp;
    private double activePowerKw;
    private double voltageV;
    private double currentA;
    private double cumulativeEnergyKwh;
    private double socPercent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    @JsonIgnore
    private ChargingSessionEntity session;

    public MeterReadingEntity() {
        this.timestamp = Instant.now();
    }

    public MeterReadingEntity(double activePowerKw, double voltageV, double currentA,
                              double cumulativeEnergyKwh, double socPercent) {
        this.timestamp = Instant.now();
        this.activePowerKw = activePowerKw;
        this.voltageV = voltageV;
        this.currentA = currentA;
        this.cumulativeEnergyKwh = cumulativeEnergyKwh;
        this.socPercent = socPercent;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public double getActivePowerKw() { return activePowerKw; }
    public void setActivePowerKw(double activePowerKw) { this.activePowerKw = activePowerKw; }

    public double getVoltageV() { return voltageV; }
    public void setVoltageV(double voltageV) { this.voltageV = voltageV; }

    public double getCurrentA() { return currentA; }
    public void setCurrentA(double currentA) { this.currentA = currentA; }

    public double getCumulativeEnergyKwh() { return cumulativeEnergyKwh; }
    public void setCumulativeEnergyKwh(double cumulativeEnergyKwh) { this.cumulativeEnergyKwh = cumulativeEnergyKwh; }

    public double getSocPercent() { return socPercent; }
    public void setSocPercent(double socPercent) { this.socPercent = socPercent; }

    public ChargingSessionEntity getSession() { return session; }
    public void setSession(ChargingSessionEntity session) { this.session = session; }
}
