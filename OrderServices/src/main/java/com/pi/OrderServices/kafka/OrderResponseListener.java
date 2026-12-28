package com.pi.OrderServices.kafka;

import com.pi.OrderServices.messages.OrderResponseMessage;
import com.pi.OrderServices.config.KafkaTopicConfig;
import com.pi.OrderServices.services.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Écoute les réponses asynchrones du microservice Restaurant
@Component
public class OrderResponseListener {

    private final OrderService orderService;

    public OrderResponseListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = KafkaTopicConfig.ORDER_RESPONSE_TOPIC, groupId = "order-service")
    public void onRestaurantResponse(OrderResponseMessage response) {
        orderService.handleRestaurantResponse(response);
    }
}
