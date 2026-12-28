package com.pi.KitchenServices.entities;

public enum TicketState {
    created,     // ticket créé par le restaurant
    accepted,    // accepté, temps de préparation et de livraison fixés
    preparing,   // en cours de préparation par le cuisinier
    ready,       // prêt, en attente du courtier
    pickedUp,    // récupéré par le courtier
    canceled     // annulé
}