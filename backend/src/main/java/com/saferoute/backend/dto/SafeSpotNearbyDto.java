package com.saferoute.backend.dto;

public class SafeSpotNearbyDto {

    private SafeSpotDto spot;
    private double distanceKm;
    private String distanceFormatted;

    public SafeSpotNearbyDto() {
    }

    public SafeSpotNearbyDto(SafeSpotDto spot, double distanceKm, String distanceFormatted) {
        this.spot = spot;
        this.distanceKm = distanceKm;
        this.distanceFormatted = distanceFormatted;
    }

    public SafeSpotDto getSpot() {
        return spot;
    }

    public void setSpot(SafeSpotDto spot) {
        this.spot = spot;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public String getDistanceFormatted() {
        return distanceFormatted;
    }

    public void setDistanceFormatted(String distanceFormatted) {
        this.distanceFormatted = distanceFormatted;
    }
}
