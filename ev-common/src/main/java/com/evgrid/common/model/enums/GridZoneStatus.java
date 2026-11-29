package com.evgrid.common.model.enums;

public enum GridZoneStatus {
    NORMAL("Grid running stably within normal capacity limits"),
    ELEVATED("Approaching peak feeder threshold, active balancing engaged"),
    CRITICAL("Grid demand exceeds safe threshold, heavy throttling active"),
    EMERGENCY_CURTAILMENT("Severe grid overload, low-priority charging halted");

    private final String description;

    GridZoneStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
