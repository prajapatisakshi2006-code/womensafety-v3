package com.saferoute.backend.service;

import com.saferoute.backend.dto.SafeSpotDto;
import com.saferoute.backend.dto.SafeSpotNearbyDto;
import com.saferoute.backend.entity.SafeSpot;
import com.saferoute.backend.exception.BadRequestException;
import com.saferoute.backend.exception.ResourceNotFoundException;
import com.saferoute.backend.repository.SafeSpotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SafeSpotService {

    private final SafeSpotRepository safeSpotRepository;

    public SafeSpotService(SafeSpotRepository safeSpotRepository) {
        this.safeSpotRepository = safeSpotRepository;
    }

    public List<SafeSpotDto> getAllSafeSpots(String type, Boolean activeOnly) {
        List<SafeSpot> spots;
        boolean onlyActive = activeOnly == null || activeOnly;

        if (type != null && !type.isBlank()) {
            String cleanType = type.trim().toLowerCase();
            spots = onlyActive ? safeSpotRepository.findByTypeAndActiveTrue(cleanType)
                               : safeSpotRepository.findByType(cleanType);
        } else {
            spots = onlyActive ? safeSpotRepository.findByActiveTrue()
                               : safeSpotRepository.findAll();
        }

        return spots.stream().map(this::toDto).collect(Collectors.toList());
    }

    public SafeSpotDto getSafeSpotById(Long id) {
        SafeSpot spot = safeSpotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Safe spot with id " + id + " not found"));
        return toDto(spot);
    }

    @Transactional
    public SafeSpotDto createSafeSpot(SafeSpotDto dto) {
        validateType(dto.getType());

        SafeSpot spot = new SafeSpot();
        spot.setType(dto.getType().trim().toLowerCase());
        spot.setName(dto.getName().trim());
        spot.setLat(dto.getLat());
        spot.setLng(dto.getLng());
        spot.setPhone(dto.getPhone() != null && !dto.getPhone().isBlank() ? dto.getPhone().trim() : "112");
        spot.setDetails(dto.getDetails() != null ? dto.getDetails().trim() : null);
        spot.setActive(dto.getActive() != null ? dto.getActive() : true);

        SafeSpot saved = safeSpotRepository.save(spot);
        return toDto(saved);
    }

    @Transactional
    public SafeSpotDto updateSafeSpot(Long id, SafeSpotDto dto) {
        SafeSpot spot = safeSpotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Safe spot with id " + id + " not found"));

        if (dto.getType() != null && !dto.getType().isBlank()) {
            validateType(dto.getType());
            spot.setType(dto.getType().trim().toLowerCase());
        }
        if (dto.getName() != null && !dto.getName().isBlank()) {
            spot.setName(dto.getName().trim());
        }
        if (dto.getLat() != null) {
            spot.setLat(dto.getLat());
        }
        if (dto.getLng() != null) {
            spot.setLng(dto.getLng());
        }
        if (dto.getPhone() != null) {
            spot.setPhone(dto.getPhone().trim());
        }
        if (dto.getDetails() != null) {
            spot.setDetails(dto.getDetails().trim());
        }
        if (dto.getActive() != null) {
            spot.setActive(dto.getActive());
        }

        SafeSpot updated = safeSpotRepository.save(spot);
        return toDto(updated);
    }

    @Transactional
    public void deleteSafeSpot(Long id) {
        if (!safeSpotRepository.existsById(id)) {
            throw new ResourceNotFoundException("Safe spot with id " + id + " not found");
        }
        safeSpotRepository.deleteById(id);
    }

    /**
     * Calculates nearby safe spots ranked by distance from the user's GPS coordinates using Haversine formula.
     */
    public List<SafeSpotNearbyDto> findNearbySafeSpots(double userLat, double userLng, double radiusKm, String type) {
        List<SafeSpot> spots = (type != null && !type.isBlank())
                ? safeSpotRepository.findByTypeAndActiveTrue(type.trim().toLowerCase())
                : safeSpotRepository.findByActiveTrue();

        double maxRadius = radiusKm > 0 ? radiusKm : 50.0; // default 50 km boundary

        return spots.stream()
                .map(s -> {
                    double dist = haversineDistance(userLat, userLng, s.getLat(), s.getLng());
                    String formatted = dist < 1.0 ? String.format("%d m away", Math.round(dist * 1000))
                                                  : String.format("%.1f km away", dist);
                    return new SafeSpotNearbyDto(toDto(s), dist, formatted);
                })
                .filter(dto -> dto.getDistanceKm() <= maxRadius)
                .sorted(Comparator.comparingDouble(SafeSpotNearbyDto::getDistanceKm))
                .collect(Collectors.toList());
    }

    private void validateType(String type) {
        if (type == null || (!type.equalsIgnoreCase("police") && !type.equalsIgnoreCase("hospital"))) {
            throw new BadRequestException("Safe spot type must be either 'police' or 'hospital'");
        }
    }

    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // Earth radius in kilometers
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private SafeSpotDto toDto(SafeSpot spot) {
        return new SafeSpotDto(
                spot.getId(),
                spot.getType(),
                spot.getName(),
                spot.getLat(),
                spot.getLng(),
                spot.getPhone(),
                spot.getDetails(),
                spot.getActive()
        );
    }
}
