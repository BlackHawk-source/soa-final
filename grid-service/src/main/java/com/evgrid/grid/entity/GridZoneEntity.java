package com.evgrid.grid.entity;

import com.evgrid.common.model.enums.GridZoneStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "grid_zones")
public class GridZoneEntity {
    @Id
    private String zoneId;

    private String zoneName;
    private double transformerCapacityKw;
    private double baseLoadKw;
    private double solarGenerationKw;
    private double evChargingLoadKw;

    @Enumerated(EnumType.STRING)
    private GridZoneStatus status;

    private double baseTariffPerKwh;
    private double dynamicTariffPerKwh;
    private double safetyMarginPercent; // e.g. 95% = 0.95
    private Instant lastUpdated;

    public GridZoneEntity() {
        this.status = GridZoneStatus.NORMAL;
        this.safetyMarginPercent = 0.95;
        this.lastUpdated = Instant.now();
    }

    public GridZoneEntity(String zoneId, String zoneName, double transformerCapacityKw,
                          double baseLoadKw, double solarGenerationKw, double baseTariffPerKwh) {
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.transformerCapacityKw = transformerCapacityKw;
        this.baseLoadKw = baseLoadKw;
        this.solarGenerationKw = solarGenerationKw;
        this.evChargingLoadKw = 0.0;
        this.baseTariffPerKwh = baseTariffPerKwh;
        this.dynamicTariffPerKwh = baseTariffPerKwh;
        this.safetyMarginPercent = 0.95;
        this.status = GridZoneStatus.NORMAL;
        this.lastUpdated = Instant.now();
    }

    public double getEffectiveCapacityKw() {
        return (transformerCapacityKw * safetyMarginPercent) + solarGenerationKw;
    }

    public double getTotalDemandKw() {
        return baseLoadKw + evChargingLoadKw;
    }

    public double getHeadroomKw() {
        return getEffectiveCapacityKw() - getTotalDemandKw();
    }

    public double getUtilizationPercent() {
        double cap = getEffectiveCapacityKw();
        if (cap <= 0) return 100.0;
        return (getTotalDemandKw() / cap) * 100.0;
    }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public double getTransformerCapacityKw() { return transformerCapacityKw; }
    public void setTransformerCapacityKw(double transformerCapacityKw) { this.transformerCapacityKw = transformerCapacityKw; }

    public double getBaseLoadKw() { return baseLoadKw; }
    public void setBaseLoadKw(double baseLoadKw) { this.baseLoadKw = baseLoadKw; }

    public double getSolarGenerationKw() { return solarGenerationKw; }
    public void setSolarGenerationKw(double solarGenerationKw) { this.solarGenerationKw = solarGenerationKw; }

    public double getEvChargingLoadKw() { return evChargingLoadKw; }
    public void setEvChargingLoadKw(double evChargingLoadKw) { this.evChargingLoadKw = evChargingLoadKw; }

    public GridZoneStatus getStatus() { return status; }
    public void setStatus(GridZoneStatus status) { this.status = status; }

    public double getBaseTariffPerKwh() { return baseTariffPerKwh; }
    public void setBaseTariffPerKwh(double baseTariffPerKwh) { this.baseTariffPerKwh = baseTariffPerKwh; }

    public double getDynamicTariffPerKwh() { return dynamicTariffPerKwh; }
    public void setDynamicTariffPerKwh(double dynamicTariffPerKwh) { this.dynamicTariffPerKwh = dynamicTariffPerKwh; }

    public double getSafetyMarginPercent() { return safetyMarginPercent; }
    public void setSafetyMarginPercent(double safetyMarginPercent) { this.safetyMarginPercent = safetyMarginPercent; }

    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
