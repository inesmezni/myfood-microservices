package com.pi.CourtierServices.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "Courier")
public class Courier {

    @Id
    @Column(name = "Cin", length = 8)
    private String cin;              // numéro de la carte d'identité

    @Column(name = "Nom")
    private String nom;              // nom du courtier

    @Column(name = "Telephone")
    private String telephone;        // numéro de téléphone du courtier

    @Column(name = "Disponible")
    private Boolean disponible;      // indique s'il est disponible

    // Position actuelle du courtier
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "idLocation")
    private Location location;

    public Courier() {}

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
}