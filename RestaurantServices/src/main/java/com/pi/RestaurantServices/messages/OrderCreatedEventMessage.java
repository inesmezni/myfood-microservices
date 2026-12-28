package com.pi.RestaurantServices.messages;

import java.util.ArrayList;
import java.util.List;

// Message reçu de Order dans order-topic : la commande à vérifier
public class OrderCreatedEventMessage {

    private Long orderId;
    private Long consumerId;
    private Long restaurantId;
    private String status;
    private List<OrderLineItemMessage> orderLineItems = new ArrayList<>();

    public OrderCreatedEventMessage() {}

    public OrderCreatedEventMessage(Long orderId, Long consumerId, Long restaurantId,
                                    String status, List<OrderLineItemMessage> orderLineItems) {
        this.orderId = orderId;
        this.consumerId = consumerId;
        this.restaurantId = restaurantId;
        this.status = status;
        this.orderLineItems = orderLineItems;
    }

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
