package com.pi.CourtierServices.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "Location")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;              // identifiant auto-incrémenté

    @Column(name = "Longitude")
    private Double longitude;     // longitude de la position du courtier

    @Column(name = "Latitude")
    private Double latitude;      // latitude de la position du courtier

    public Location() {}

    public Location(Double longitude, Double latitude) {
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
}