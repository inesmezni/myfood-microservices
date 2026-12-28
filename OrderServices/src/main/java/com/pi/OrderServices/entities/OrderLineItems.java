package com.pi.OrderServices.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "order_line_items")
public class OrderLineItems {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;            // numéro AI

    private Integer quantite;
    private Long idMenu;

    @ManyToOne
    @JoinColumn(name = "idOrder")
    @JsonBackReference
    private Order order;

    public OrderLineItems() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }

    public Long getIdMenu() { return idMenu; }
    public void setIdMenu(Long idMenu) { this.idMenu = idMenu; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}