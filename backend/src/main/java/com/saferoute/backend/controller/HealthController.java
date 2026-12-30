package com.saferoute.backend.controller;

import com.saferoute.backend.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "System Info & Health", description = "Endpoints for backend health checks and system status")
public class HealthController {

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/health")
    @Operation(summary = "Check backend and database health status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> details = new HashMap<>();
        details.put("service", "SafeRoute Women Safety Backend");
        details.put("status", "UP");

        boolean dbConnected = false;
        if (jdbcTemplate != null) {
            try {
                jdbcTemplate.execute("SELECT 1");
                dbConnected = true;
            } catch (Exception e) {
                details.put("dbError", e.getMessage());
            }
        }
        details.put("databaseConnected", dbConnected);

        return ResponseEntity.ok(ApiResponse.ok("SafeRoute backend is healthy", details));
    }

    @GetMapping("/info")
    @Operation(summary = "Get project architecture and API capabilities info for college demo")
    public ResponseEntity<ApiResponse<Map<String, Object>>> projectInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("app", "SafeRoute — AI-Powered Women's Safety Navigation");
        info.put("version", "3.0.0");
        info.put("framework", "Spring Boot 3.3.4 (Java 21/24)");
        info.put("database", "Supabase PostgreSQL");
        info.put("modules", List.of(
                "Emergency Contacts API (/api/contacts)",
                "SOS Live GPS Dispatch API (/api/sos)",
                "Safe Spots & Nearby Haversine Filter (/api/safespots)",
                "Interactive OpenAPI Swagger Docs (/swagger-ui/index.html)"
        ));
        return ResponseEntity.ok(ApiResponse.ok("SafeRoute Project Info", info));
    }
}
