package com.pi.DeliveryServices.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Delivery")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;                       // identifiant de la livraison

    @Column(name = "orderId")
    private Long orderId;                  // numéro de la commande

    @Column(name = "restaurantId")
    private Long restaurantId;             // restaurant de départ

    @Column(name = "courierCin", length = 8)
    private String courierCin;             // CIN du courtier affecté

    @Column(name = "deliveryAdress")
    private Long deliveryAdress;           // numéro de l'adresse de livraison

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DeliveryStatus status;         // état de la livraison

    @Column(name = "assignedTime")
    private LocalDateTime assignedTime;    // affectation du courtier

    @Column(name = "pickedUpTime")
    private LocalDateTime pickedUpTime;    // récupération au restaurant

    @Column(name = "deliveredTime")
    private LocalDateTime deliveredTime;   // remise au client

    public Delivery() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getCourierCin() { return courierCin; }
    public void setCourierCin(String courierCin) { this.courierCin = courierCin; }

    public Long getDeliveryAdress() { return deliveryAdress; }
    public void setDeliveryAdress(Long deliveryAdress) { this.deliveryAdress = deliveryAdress; }

    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }

    public LocalDateTime getAssignedTime() { return assignedTime; }
    public void setAssignedTime(LocalDateTime assignedTime) { this.assignedTime = assignedTime; }

    public LocalDateTime getPickedUpTime() { return pickedUpTime; }
    public void setPickedUpTime(LocalDateTime pickedUpTime) { this.pickedUpTime = pickedUpTime; }

    public LocalDateTime getDeliveredTime() { return deliveredTime; }
    public void setDeliveredTime(LocalDateTime deliveredTime) { this.deliveredTime = deliveredTime; }
}