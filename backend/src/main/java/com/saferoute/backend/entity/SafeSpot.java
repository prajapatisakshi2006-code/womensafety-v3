package com.saferoute.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "safe_spots", schema = "public")
public class SafeSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type; // 'police' or 'hospital'

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lng;

    private String phone = "112";

    private String details;

    @Column(nullable = false)
    private Boolean active = true;

    public SafeSpot() {
    }

    public SafeSpot(String type, String name, Double lat, Double lng, String phone, String details, Boolean active) {
        this.type = type;
        this.name = name;
        this.lat = lat;
        this.lng = lng;
        this.phone = phone != null ? phone : "112";
        this.details = details;
        this.active = active != null ? active : true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
