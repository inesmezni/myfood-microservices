package com.pi.RestaurantServices.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "Menu")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;              // numéro auto-incrémenté

    @Column(name = "Nom")
    private String nom;           // nom du menu

    @Column(name = "Prix")
    private Double prix;          // prix du menu

    @ManyToOne
    @JoinColumn(name = "numeroRestaurant")
    @JsonBackReference
    private Restaurant restaurant;

    public Menu() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }

    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
}