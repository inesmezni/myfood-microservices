package com.pi.OrderServices.messages;

// Message reçu de Kitchen dans topic ticket-events  à chaque changement d'état d'un ticket
@SuppressWarnings("unused")
public class TicketEventMessage {

    private Long ticketId;
    private Long orderId;
    private Long restaurantId;
    private String state;            // accepted, ready ou canceled
    private Integer preparingTime;   // temps de préparation (minutes)
    private Integer pickedUpTime;    // temps de livraison (minutes)

    public TicketEventMessage() {}

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public Integer getPreparingTime() { return preparingTime; }
    public void setPreparingTime(Integer preparingTime) { this.preparingTime = preparingTime; }

    public Integer getPickedUpTime() { return pickedUpTime; }
    public void setPickedUpTime(Integer pickedUpTime) { this.pickedUpTime = pickedUpTime; }
}