package com.pi.KitchenServices.messages;


public class TicketEventMessage {

    private Long ticketId;
    private Long orderId;
    private Long restaurantId;
    private String state;            // accepted, ready ou canceled
    private Integer preparingTime;   // temps de préparation (minutes)
    private Integer pickedUpTime;    // temps de livraison (minutes)

    public TicketEventMessage() {}

    public TicketEventMessage(Long ticketId, Long orderId, Long restaurantId, String state,
                              Integer preparingTime, Integer pickedUpTime) {
        this.ticketId = ticketId;
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.state = state;
        this.preparingTime = preparingTime;
        this.pickedUpTime = pickedUpTime;
    }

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