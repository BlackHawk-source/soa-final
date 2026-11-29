package com.evgrid.common.model.enums;

public enum ChargingPriority {
    NORMAL(1.0, "Standard domestic or commuter charging"),
    HIGH(1.5, "Urgent departure or premium tariff subscription"),
    VIP(2.0, "Emergency fleet, medical, or guaranteed-peak slot"),
    EMERGENCY(3.0, "First responder or mission-critical EV");

    private final double weight;
    private final String description;

    ChargingPriority(double weight, String description) {
        this.weight = weight;
        this.description = description;
    }

    public double getWeight() {
        return weight;
    }

    public String getDescription() {
        return description;
    }
}
