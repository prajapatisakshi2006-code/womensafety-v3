package com.saferoute.backend;

import com.saferoute.backend.dto.SafeSpotDto;
import com.saferoute.backend.dto.SafeSpotNearbyDto;
import com.saferoute.backend.service.SafeSpotService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("local")
class SafeRouteApplicationTests {

    @Autowired
    private SafeSpotService safeSpotService;

    @BeforeEach
    void setUp() {
        SafeSpotDto spot = new SafeSpotDto();
        spot.setType("police");
        spot.setName("Central Women Safety Police Desk");
        spot.setLat(28.6194);
        spot.setLng(77.2132);
        spot.setPhone("1091 / 112");
        spot.setDetails("24/7 women police helpdesk");
        spot.setActive(true);
        safeSpotService.createSafeSpot(spot);
    }

    @Test
    void contextLoads() {
        assertNotNull(safeSpotService, "SafeSpotService should be loaded in Spring context");
    }

    @Test
    void testNearbySafeSpotCalculation() {
        // Query near Delhi coordinates (approx Central Women Safety Police Desk)
        List<SafeSpotNearbyDto> nearby = safeSpotService.findNearbySafeSpots(28.6194, 77.2132, 20.0, null);
        assertNotNull(nearby);
        assertFalse(nearby.isEmpty(), "Should find safe spots near coordinates");
        assertTrue(nearby.get(0).getDistanceKm() < 1.0, "Closest spot should be under 1km");
        assertEquals("Central Women Safety Police Desk", nearby.get(0).getSpot().getName());
    }
}
