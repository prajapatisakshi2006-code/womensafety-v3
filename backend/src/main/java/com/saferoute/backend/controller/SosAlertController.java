package com.saferoute.backend.controller;

import com.saferoute.backend.dto.ApiResponse;
import com.saferoute.backend.dto.SosAlertRequest;
import com.saferoute.backend.dto.SosAlertResponse;
import com.saferoute.backend.entity.SosEvent;
import com.saferoute.backend.service.SosAlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sos")
@Tag(name = "SOS Alerts", description = "Endpoints for triggering emergency SOS distress alerts and inspecting dispatch logs")
public class SosAlertController {

    private final SosAlertService sosService;

    public SosAlertController(SosAlertService sosService) {
        this.sosService = sosService;
    }

    @PostMapping("/alerts")
    @Operation(summary = "Trigger an Emergency SOS alert with user's live GPS coordinates")
    public ResponseEntity<ApiResponse<SosAlertResponse>> triggerSosAlert(
            @Valid @RequestBody SosAlertRequest request) {
        SosAlertResponse response = sosService.triggerSos(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("SOS alert dispatched successfully", response));
    }

    // Alias shortcut endpoint POST /api/sos
    @PostMapping
    @Operation(summary = "Alias to trigger SOS alert")
    public ResponseEntity<ApiResponse<SosAlertResponse>> triggerSosAlias(
            @Valid @RequestBody SosAlertRequest request) {
        return triggerSosAlert(request);
    }

    @GetMapping("/alerts")
    @Operation(summary = "Fetch all SOS alerts history (latest first)")
    public ResponseEntity<ApiResponse<List<SosEvent>>> getAllAlerts() {
        List<SosEvent> events = sosService.getAllAlerts();
        return ResponseEntity.ok(ApiResponse.ok("SOS events retrieved", events));
    }

    @GetMapping("/alerts/recent")
    @Operation(summary = "Fetch recent SOS alerts within the last N hours (e.g. 24h)")
    public ResponseEntity<ApiResponse<List<SosEvent>>> getRecentAlerts(
            @RequestParam(defaultValue = "24") int hours) {
        List<SosEvent> events = sosService.getRecentAlerts(hours);
        return ResponseEntity.ok(ApiResponse.ok(String.format("Recent SOS events in last %d hours", hours), events));
    }

    @GetMapping("/alerts/{id}")
    @Operation(summary = "Get a specific SOS alert by ID")
    public ResponseEntity<ApiResponse<SosEvent>> getAlertById(@PathVariable Long id) {
        SosEvent event = sosService.getAlertById(id);
        return ResponseEntity.ok(ApiResponse.ok("SOS alert details", event));
    }

    @GetMapping("/alerts/user/{userId}")
    @Operation(summary = "Get SOS alert history for a specific user")
    public ResponseEntity<ApiResponse<List<SosEvent>>> getAlertsByUser(@PathVariable UUID userId) {
        List<SosEvent> events = sosService.getAlertsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok("User SOS history", events));
    }
}
