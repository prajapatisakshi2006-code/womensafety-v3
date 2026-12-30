package com.saferoute.backend.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public class SosAlertResponse {

    private Long id;
    private UUID userId;
    private Double lat;
    private Double lng;
    private OffsetDateTime createdAt;
    private String status;
    private String googleMapsLink;
    private int contactsNotifiedCount;
    private String dispatchMessage;

    public SosAlertResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLng() {
        return lng;
    }

    public void setLng(Double lng) {
        this.lng = lng;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGoogleMapsLink() {
        return googleMapsLink;
    }

    public void setGoogleMapsLink(String googleMapsLink) {
        this.googleMapsLink = googleMapsLink;
    }

    public int getContactsNotifiedCount() {
        return contactsNotifiedCount;
    }

    public void setContactsNotifiedCount(int contactsNotifiedCount) {
        this.contactsNotifiedCount = contactsNotifiedCount;
    }

    public String getDispatchMessage() {
        return dispatchMessage;
    }

    public void setDispatchMessage(String dispatchMessage) {
        this.dispatchMessage = dispatchMessage;
    }
}
