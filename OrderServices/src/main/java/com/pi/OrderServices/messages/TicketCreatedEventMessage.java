package com.pi.OrderServices.messages;

// Message reçu de Kitchen dans le topic ticket-events quand le ticket d'une commande est créé
@SuppressWarnings("unused")
public class TicketCreatedEventMessage {

    private Long orderId;
    private Long ticketId;
    private Integer preparingTime;   // temps de préparation (minutes)
    private Integer pickedUpTime;    // temps de livraison (minutes)

    public TicketCreatedEventMessage() {}

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public Integer getPreparingTime() { return preparingTime; }
    public void setPreparingTime(Integer preparingTime) { this.preparingTime = preparingTime; }

    public Integer getPickedUpTime() { return pickedUpTime; }
    public void setPickedUpTime(Integer pickedUpTime) { this.pickedUpTime = pickedUpTime; }
}
