package com.saferoute.backend.controller;

import com.saferoute.backend.dto.ApiResponse;
import com.saferoute.backend.dto.SafeSpotDto;
import com.saferoute.backend.dto.SafeSpotNearbyDto;
import com.saferoute.backend.service.SafeSpotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/safespots")
@Tag(name = "Safe Spots", description = "Endpoints for managing and querying police desks and 24/7 hospitals")
public class SafeSpotController {

    private final SafeSpotService safeSpotService;

    public SafeSpotController(SafeSpotService safeSpotService) {
        this.safeSpotService = safeSpotService;
    }

    @GetMapping
    @Operation(summary = "Get all safe spots (filter by type: 'police' or 'hospital', and active status)")
    public ResponseEntity<ApiResponse<List<SafeSpotDto>>> getAllSafeSpots(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "true") Boolean activeOnly) {
        List<SafeSpotDto> spots = safeSpotService.getAllSafeSpots(type, activeOnly);
        return ResponseEntity.ok(ApiResponse.ok("Safe spots retrieved", spots));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby safe havens sorted by distance using Haversine algorithm")
    public ResponseEntity<ApiResponse<List<SafeSpotNearbyDto>>> getNearbySafeSpots(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "15.0") double radiusKm,
            @RequestParam(required = false) String type) {
        List<SafeSpotNearbyDto> nearby = safeSpotService.findNearbySafeSpots(lat, lng, radiusKm, type);
        return ResponseEntity.ok(ApiResponse.ok("Nearby safe spots calculated", nearby));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific safe spot by ID")
    public ResponseEntity<ApiResponse<SafeSpotDto>> getSafeSpotById(@PathVariable Long id) {
        SafeSpotDto spot = safeSpotService.getSafeSpotById(id);
        return ResponseEntity.ok(ApiResponse.ok("Safe spot found", spot));
    }

    @PostMapping
    @Operation(summary = "Create a new safe spot (Police or Hospital)")
    public ResponseEntity<ApiResponse<SafeSpotDto>> createSafeSpot(
            @Valid @RequestBody SafeSpotDto dto) {
        SafeSpotDto created = safeSpotService.createSafeSpot(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Safe spot created successfully", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing safe spot")
    public ResponseEntity<ApiResponse<SafeSpotDto>> updateSafeSpot(
            @PathVariable Long id,
            @Valid @RequestBody SafeSpotDto dto) {
        SafeSpotDto updated = safeSpotService.updateSafeSpot(id, dto);
        return ResponseEntity.ok(ApiResponse.ok("Safe spot updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a safe spot")
    public ResponseEntity<ApiResponse<Void>> deleteSafeSpot(@PathVariable Long id) {
        safeSpotService.deleteSafeSpot(id);
        return ResponseEntity.ok(ApiResponse.ok("Safe spot deleted successfully"));
    }
}
