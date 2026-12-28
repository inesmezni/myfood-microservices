package com.pi.OrderServices.messages;
@SuppressWarnings("unused")

// Message reçu de Restaurant dans order-response-topic : résultat de la vérification
public class OrderResponseMessage {

    private Long orderId;
    private Long restaurantId;
    private boolean disponible;     // true = restaurant et menus disponibles
    private String message;         // explication (raison du refus éventuel)
    private Double montantTotal;    // somme prix * quantité (null si refusée)

    public OrderResponseMessage() {}

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(Double montantTotal) { this.montantTotal = montantTotal; }
}
