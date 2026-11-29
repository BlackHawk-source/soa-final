package com.evgrid.common.model.enums;

public enum ConnectorType {
    TYPE_2("AC Type 2 (Mennekes)", 22.0),
    CCS1("Combined Charging System 1", 150.0),
    CCS2("Combined Charging System 2 (Euro)", 350.0),
    CHADEMO("CHAdeMO DC Fast", 62.5),
    NACS_TESLA("North American Charging Standard", 250.0);

    private final String description;
    private final double defaultMaxKw;

    ConnectorType(String description, double defaultMaxKw) {
        this.description = description;
        this.defaultMaxKw = defaultMaxKw;
    }

    public String getDescription() {
        return description;
    }

    public double getDefaultMaxKw() {
        return defaultMaxKw;
    }
}
