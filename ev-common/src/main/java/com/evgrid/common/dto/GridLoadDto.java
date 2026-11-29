package com.evgrid.common.dto;

import com.evgrid.common.model.enums.GridZoneStatus;
import java.time.Instant;

public class GridLoadDto {
    private String zoneId;
    private String zoneName;
    private double transformerCapacityKw;
    private double baseLoadKw;
    private double evChargingLoadKw;
    private double solarGenerationKw;
    private double totalDemandKw;
    private double headroomKw;
    private double utilizationPercent;
    private GridZoneStatus status;
    private double dynamicTariffPerKwh;
    private int activeSessionCount;
    private Instant lastUpdated;

    public GridLoadDto() {
        this.lastUpdated = Instant.now();
    }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public double getTransformerCapacityKw() { return transformerCapacityKw; }
    public void setTransformerCapacityKw(double transformerCapacityKw) { this.transformerCapacityKw = transformerCapacityKw; }

    public double getBaseLoadKw() { return baseLoadKw; }
    public void setBaseLoadKw(double baseLoadKw) { this.baseLoadKw = baseLoadKw; }

    public double getEvChargingLoadKw() { return evChargingLoadKw; }
    public void setEvChargingLoadKw(double evChargingLoadKw) { this.evChargingLoadKw = evChargingLoadKw; }

    public double getSolarGenerationKw() { return solarGenerationKw; }
    public void setSolarGenerationKw(double solarGenerationKw) { this.solarGenerationKw = solarGenerationKw; }

    public double getTotalDemandKw() { return totalDemandKw; }
    public void setTotalDemandKw(double totalDemandKw) { this.totalDemandKw = totalDemandKw; }

    public double getHeadroomKw() { return headroomKw; }
    public void setHeadroomKw(double headroomKw) { this.headroomKw = headroomKw; }

    public double getUtilizationPercent() { return utilizationPercent; }
    public void setUtilizationPercent(double utilizationPercent) { this.utilizationPercent = utilizationPercent; }

    public GridZoneStatus getStatus() { return status; }
    public void setStatus(GridZoneStatus status) { this.status = status; }

    public double getDynamicTariffPerKwh() { return dynamicTariffPerKwh; }
    public void setDynamicTariffPerKwh(double dynamicTariffPerKwh) { this.dynamicTariffPerKwh = dynamicTariffPerKwh; }

    public int getActiveSessionCount() { return activeSessionCount; }
    public void setActiveSessionCount(int activeSessionCount) { this.activeSessionCount = activeSessionCount; }

    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
