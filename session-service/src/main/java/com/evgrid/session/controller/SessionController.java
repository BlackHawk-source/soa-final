package com.evgrid.session.controller;

import com.evgrid.common.dto.ApiResponse;
import com.evgrid.common.dto.MeterTelemetryDto;
import com.evgrid.common.dto.SessionResponse;
import com.evgrid.common.dto.SessionStartRequest;
import com.evgrid.session.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<SessionResponse>> startSession(@Valid @RequestBody SessionStartRequest request) {
        SessionResponse response = sessionService.startSession(request);
        return ResponseEntity.ok(ApiResponse.ok("Charging session started", response));
    }

    @PostMapping("/{sessionId}/stop")
    public ResponseEntity<ApiResponse<SessionResponse>> stopSession(@PathVariable("sessionId") String sessionId) {
        return sessionService.stopSession(sessionId)
                .map(resp -> ResponseEntity.ok(ApiResponse.ok("Charging session completed", resp)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("Session not found: " + sessionId)));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getActiveSessions(@RequestParam(name = "gridZoneId", required = false) String gridZoneId) {
        List<SessionResponse> active = sessionService.getActiveSessions(gridZoneId);
        return ResponseEntity.ok(ApiResponse.ok(active));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<SessionResponse>> getSessionById(@PathVariable("sessionId") String sessionId) {
        return sessionService.getSessionById(sessionId)
                .map(resp -> ResponseEntity.ok(ApiResponse.ok(resp)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("Session not found: " + sessionId)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getSessionsByUser(@PathVariable("userId") String userId) {
        List<SessionResponse> list = sessionService.getSessionsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @PostMapping("/{sessionId}/meter")
    public ResponseEntity<ApiResponse<Boolean>> recordMeter(@PathVariable("sessionId") String sessionId, @RequestBody MeterTelemetryDto dto) {
        dto.setSessionId(sessionId);
        boolean success = sessionService.processMeterReading(dto);
        return ResponseEntity.ok(ApiResponse.ok("Meter recorded", success));
    }
}
