package com.pi.RestaurantServices.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Adresse")
public class Restaurant {

    @Id
    @Column(name = "Numero")
    private Long numero;          // numéro de l'appartement du restaurant

    @Column(name = "Nom")
    private String nom;           // nom du restaurant

    @Column(name = "Rue")
    private String rue;           // rue du restaurant

    @Column(name = "Cite")
    private String cite;          // cité du restaurant

    @Column(name = "Ville")
    private String ville;         // ville du restaurant

    // Un restaurant propose plusieurs menus
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Menu> menus = new ArrayList<>();

    public Restaurant() {}

    public void addMenu(Menu menu) {
        menu.setRestaurant(this);
        this.menus.add(menu);
    }

    public Long getNumero() { return numero; }
    public void setNumero(Long numero) { this.numero = numero; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getRue() { return rue; }
    public void setRue(String rue) { this.rue = rue; }

    public String getCite() { return cite; }
    public void setCite(String cite) { this.cite = cite; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public List<Menu> getMenus() { return menus; }
    public void setMenus(List<Menu> menus) { this.menus = menus; }
}