package com.pi.KitchenServices.kafka;

import com.pi.KitchenServices.config.KafkaTopicConfig;
import com.pi.KitchenServices.messages.OrderCreatedEventMessage;
import com.pi.KitchenServices.services.TicketService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Reçoit les OrderCreatedEvent publiés par Order dans order-created
@Component
public class OrderCreatedListener {

    private final TicketService ticketService;

    public OrderCreatedListener(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @KafkaListener(topics = KafkaTopicConfig.ORDER_CREATED_TOPIC, groupId = "kitchen-service")
    public void onOrderCreated(OrderCreatedEventMessage event) {
        ticketService.createTicketFromOrder(event);
    }
}
