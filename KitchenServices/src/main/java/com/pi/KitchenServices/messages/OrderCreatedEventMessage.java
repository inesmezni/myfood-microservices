package com.pi.KitchenServices.messages;

import java.util.ArrayList;
import java.util.List;

// Message reçu de Order dans le topic order-created (même format que dans Order)
@SuppressWarnings("unused")
public class OrderCreatedEventMessage {

    private Long orderId;
    private Long consumerId;
    private Long restaurantId;
    private String status;
    private List<OrderLineItemMessage> orderLineItems = new ArrayList<>();

    public OrderCreatedEventMessage() {}

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getConsumerId() { return consumerId; }
    public void setConsumerId(Long consumerId) { this.consumerId = consumerId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<OrderLineItemMessage> getOrderLineItems() { return orderLineItems; }
    public void setOrderLineItems(List<OrderLineItemMessage> orderLineItems) { this.orderLineItems = orderLineItems; }
}
