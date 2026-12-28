package com.pi.KitchenServices.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "LineItems")
public class LineItems {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;                 // numéro AI

    @Column(name = "quantite")
    private Integer quantite;        // quantité du menu à préparer

    @Column(name = "idMenu")
    private Long idMenu;             // numéro du menu à préparer

    @ManyToOne
    @JoinColumn(name = "idTicket")   // numéro du ticket
    @JsonBackReference
    private Ticket ticket;

    public LineItems() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }

    public Long getIdMenu() { return idMenu; }
    public void setIdMenu(Long idMenu) { this.idMenu = idMenu; }

    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }
}