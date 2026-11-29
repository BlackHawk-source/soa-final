package com.evgrid.common.dto;

import com.evgrid.common.model.enums.StationStatus;
import java.util.ArrayList;
import java.util.List;

public class StationDto {
    private String stationId;
    private String stationName;
    private String hubId;
    private String gridZoneId;
    private double maxStationPowerKw;
    private double currentActivePowerKw;
    private StationStatus status;
    private double latitude;
    private double longitude;
    private String ocppProtocolVersion;
    private List<ConnectorDto> connectors = new ArrayList<>();

    public StationDto() {}

    public StationDto(String stationId, String stationName, String hubId, String gridZoneId,
                      double maxStationPowerKw, double currentActivePowerKw, StationStatus status,
                      double latitude, double longitude, String ocppProtocolVersion,
                      List<ConnectorDto> connectors) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.hubId = hubId;
        this.gridZoneId = gridZoneId;
        this.maxStationPowerKw = maxStationPowerKw;
        this.currentActivePowerKw = currentActivePowerKw;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
        this.ocppProtocolVersion = ocppProtocolVersion;
        this.connectors = connectors != null ? connectors : new ArrayList<>();
    }

    public String getStationId() { return stationId; }
    public void setStationId(String stationId) { this.stationId = stationId; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public String getHubId() { return hubId; }
    public void setHubId(String hubId) { this.hubId = hubId; }

    public String getGridZoneId() { return gridZoneId; }
    public void setGridZoneId(String gridZoneId) { this.gridZoneId = gridZoneId; }

    public double getMaxStationPowerKw() { return maxStationPowerKw; }
    public void setMaxStationPowerKw(double maxStationPowerKw) { this.maxStationPowerKw = maxStationPowerKw; }

    public double getCurrentActivePowerKw() { return currentActivePowerKw; }
    public void setCurrentActivePowerKw(double currentActivePowerKw) { this.currentActivePowerKw = currentActivePowerKw; }

    public StationStatus getStatus() { return status; }
    public void setStatus(StationStatus status) { this.status = status; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getOcppProtocolVersion() { return ocppProtocolVersion; }
    public void setOcppProtocolVersion(String ocppProtocolVersion) { this.ocppProtocolVersion = ocppProtocolVersion; }

    public List<ConnectorDto> getConnectors() { return connectors; }
    public void setConnectors(List<ConnectorDto> connectors) { this.connectors = connectors; }
}
