package com.evgrid.common.model.enums;

public enum LoadBalancingStrategy {
    EQUAL_SHARE("Divides available grid capacity equally among active connectors"),
    SOC_PRIORITY("Allocates more power to vehicles with lower state of charge"),
    TIME_CRITICAL("Prioritizes vehicles with earliest departure time"),
    DYNAMIC_PROPORTIONAL("Intelligent multi-factor optimization balancing SOC, priority, and feeder limits");

    private final String description;

    LoadBalancingStrategy(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
