package com.evgrid.station.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "charging_hubs")
public class ChargingHubEntity {
    @Id
    private String hubId;
    private String name;
    private String address;
    private String gridZoneId;
    private double totalGridFeedCapacityKw;

    public ChargingHubEntity() {}

    public ChargingHubEntity(String hubId, String name, String address, String gridZoneId, double totalGridFeedCapacityKw) {
        this.hubId = hubId;
        this.name = name;
        this.address = address;
        this.gridZoneId = gridZoneId;
        this.totalGridFeedCapacityKw = totalGridFeedCapacityKw;
    }

    public String getHubId() { return hubId; }
    public void setHubId(String hubId) { this.hubId = hubId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getGridZoneId() { return gridZoneId; }
    public void setGridZoneId(String gridZoneId) { this.gridZoneId = gridZoneId; }

    public double getTotalGridFeedCapacityKw() { return totalGridFeedCapacityKw; }
    public void setTotalGridFeedCapacityKw(double totalGridFeedCapacityKw) { this.totalGridFeedCapacityKw = totalGridFeedCapacityKw; }
}
