package com.pi.DeliveryServices.entities;

public enum DeliveryStatus {
    created,      // livraison créée, sans courtier
    assigned,     // courtier affecté
    pickedUp,     // commande récupérée au restaurant
    delivered,    // commande remise au client
    canceled      // livraison annulée
}
