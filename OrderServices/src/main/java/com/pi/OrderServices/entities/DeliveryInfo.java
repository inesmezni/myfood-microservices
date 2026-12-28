package com.pi.OrderServices.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class DeliveryInfo {

    @Column(name = "deliveryTime")
    private Integer deliveryTime;     // temps nécessaire pour la livraison (minutes)

    @Column(name = "deliveryAdress")
    private Long deliveryAdress;      // numéro de l'adresse de livraison

    public DeliveryInfo() {}

    public Integer getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(Integer deliveryTime) { this.deliveryTime = deliveryTime; }

    public Long getDeliveryAdress() { return deliveryAdress; }
    public void setDeliveryAdress(Long deliveryAdress) { this.deliveryAdress = deliveryAdress; }
}