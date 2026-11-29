package com.evgrid.station.controller;

import com.evgrid.common.dto.ApiResponse;
import com.evgrid.common.dto.MeterTelemetryDto;
import com.evgrid.common.dto.StationDto;
import com.evgrid.common.model.enums.StationStatus;
import com.evgrid.station.service.StationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stations")
@CrossOrigin(origins = "*")
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StationDto>>> getAllStations(
            @RequestParam(name = "gridZoneId", required = false) String gridZoneId,
            @RequestParam(name = "status", required = false) StationStatus status) {
        List<StationDto> stations = stationService.getAllStations(gridZoneId, status);
        return ResponseEntity.ok(ApiResponse.ok(stations));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StationDto>> getStationById(@PathVariable("id") String id) {
        return stationService.getStationById(id)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok(dto)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("Station not found: " + id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StationDto>> registerStation(@RequestBody StationDto dto) {
        StationDto created = stationService.registerStation(dto);
        return ResponseEntity.ok(ApiResponse.ok("Station registered successfully", created));
    }

    @PutMapping("/{id}/heartbeat")
    public ResponseEntity<ApiResponse<Boolean>> heartbeat(@PathVariable("id") String id) {
        boolean success = stationService.updateHeartbeat(id);
        if (success) {
            return ResponseEntity.ok(ApiResponse.ok("Heartbeat accepted", true));
        }
        return ResponseEntity.status(404).body(ApiResponse.error("Station not found: " + id));
    }

    @PostMapping("/connectors/{connectorId}/allocate-limit")
    public ResponseEntity<ApiResponse<Boolean>> allocateLimit(
            @PathVariable("connectorId") String connectorId,
            @RequestBody Map<String, Object> payload) {
        double allocatedKw = Double.parseDouble(payload.get("allocatedKw").toString());
        String reason = payload.getOrDefault("reason", "Grid DLM setpoint").toString();
        boolean success = stationService.applyLoadLimit(connectorId, allocatedKw, reason);
        if (success) {
            return ResponseEntity.ok(ApiResponse.ok("Power limit applied to connector", true));
        }
        return ResponseEntity.status(404).body(ApiResponse.error("Connector not found: " + connectorId));
    }

    @PostMapping("/connectors/{connectorId}/session-state")
    public ResponseEntity<ApiResponse<Boolean>> updateSessionState(
            @PathVariable("connectorId") String connectorId,
            @RequestBody Map<String, Object> payload) {
        StationStatus status = StationStatus.valueOf(payload.get("status").toString());
        String sessionId = (String) payload.get("sessionId");
        Double initialPowerKw = payload.get("initialPowerKw") != null ? Double.parseDouble(payload.get("initialPowerKw").toString()) : null;

        boolean success = stationService.updateConnectorSession(connectorId, status, sessionId, initialPowerKw);
        return ResponseEntity.ok(ApiResponse.ok("Connector state updated", success));
    }

    @PostMapping("/telemetry")
    public ResponseEntity<ApiResponse<Boolean>> ingestTelemetry(@RequestBody MeterTelemetryDto telemetry) {
        boolean success = stationService.processTelemetry(telemetry);
        return ResponseEntity.ok(ApiResponse.ok("Telemetry processed", success));
    }

    @GetMapping("/zones/{zoneId}/total-power")
    public ResponseEntity<ApiResponse<Double>> getZoneTotalPower(@PathVariable("zoneId") String zoneId) {
        double power = stationService.getZoneTotalActivePower(zoneId);
        return ResponseEntity.ok(ApiResponse.ok("Active zone EV power in kW", power));
    }
}
