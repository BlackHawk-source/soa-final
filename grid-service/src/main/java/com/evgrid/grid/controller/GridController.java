package com.evgrid.grid.controller;

import com.evgrid.common.dto.ApiResponse;
import com.evgrid.common.dto.GridBalancingInstructionDto;
import com.evgrid.common.dto.GridLoadDto;
import com.evgrid.common.dto.SessionResponse;
import com.evgrid.common.model.enums.LoadBalancingStrategy;
import com.evgrid.grid.service.GridService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grid")
@CrossOrigin(origins = "*")
public class GridController {

    private final GridService gridService;

    public GridController(GridService gridService) {
        this.gridService = gridService;
    }

    @GetMapping("/zones")
    public ResponseEntity<ApiResponse<List<GridLoadDto>>> getAllZones() {
        return ResponseEntity.ok(ApiResponse.ok(gridService.getAllZones()));
    }

    @GetMapping("/zones/{zoneId}")
    public ResponseEntity<ApiResponse<GridLoadDto>> getZoneById(@PathVariable("zoneId") String zoneId) {
        return gridService.getZoneById(zoneId)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok(dto)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("Grid Zone not found: " + zoneId)));
    }

    @PostMapping("/balance/{zoneId}")
    public ResponseEntity<ApiResponse<GridBalancingInstructionDto>> runLoadBalancing(
            @PathVariable("zoneId") String zoneId,
            @RequestParam(name = "strategy", required = false) LoadBalancingStrategy strategy,
            @RequestBody(required = false) List<SessionResponse> activeSessions) {
        GridBalancingInstructionDto instruction = gridService.calculateAndApplyLoadBalancing(zoneId, activeSessions, strategy);
        return ResponseEntity.ok(ApiResponse.ok("Grid DLM balancing executed", instruction));
    }

    @PostMapping("/zones/{zoneId}/simulate-demand")
    public ResponseEntity<ApiResponse<GridLoadDto>> simulateDemand(
            @PathVariable("zoneId") String zoneId,
            @RequestBody Map<String, Object> payload) {
        Double baseLoadKw = payload.get("baseLoadKw") != null ? Double.parseDouble(payload.get("baseLoadKw").toString()) : null;
        Double solarKw = payload.get("solarGenerationKw") != null ? Double.parseDouble(payload.get("solarGenerationKw").toString()) : null;

        GridLoadDto updated = gridService.simulateDemand(zoneId, baseLoadKw, solarKw);
        return ResponseEntity.ok(ApiResponse.ok("Grid parameters simulated", updated));
    }
}
