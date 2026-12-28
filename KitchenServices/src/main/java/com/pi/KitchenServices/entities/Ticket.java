package com.pi.KitchenServices.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Ticket")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;                    // identifiant du ticket

    @Enumerated(EnumType.STRING)
    @Column(name = "state")
    private TicketState state;          // l'état du ticket

    @Column(name = "orderId")
    private Long orderId;               // commande à l'origine du ticket

    @Column(name = "restaurantId")
    private Long restaurantId;

    @Column(name = "preparingTime")
    private Integer preparingTime;      // temps de préparation (minutes)

    @Column(name = "pickedUpTime")
    private Integer pickedUpTime;       // temps de livraison (minutes)

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<LineItems> lineItems = new ArrayList<>();

    public Ticket() {}

    public void addLineItem(LineItems item) {
        item.setTicket(this);
        this.lineItems.add(item);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TicketState getState() { return state; }
    public void setState(TicketState state) { this.state = state; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public Integer getPreparingTime() { return preparingTime; }
    public void setPreparingTime(Integer preparingTime) { this.preparingTime = preparingTime; }

    public Integer getPickedUpTime() { return pickedUpTime; }
    public void setPickedUpTime(Integer pickedUpTime) { this.pickedUpTime = pickedUpTime; }

    public List<LineItems> getLineItems() { return lineItems; }
    public void setLineItems(List<LineItems> lineItems) { this.lineItems = lineItems; }
}