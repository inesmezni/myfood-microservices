package com.pi.OrderServices.kafka;

import com.pi.OrderServices.config.KafkaTopicConfig;
import com.pi.OrderServices.messages.TicketCreatedEventMessage;
import com.pi.OrderServices.services.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Écoute les TicketCreatedEvent publiés par Kitchen dans ticket-events
@Component
public class TicketEventListener {

    private final OrderService orderService;

    public TicketEventListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = KafkaTopicConfig.TICKET_EVENTS_TOPIC, groupId = "order-service",
            containerFactory = "ticketListenerContainerFactory")
    public void onTicketCreated(TicketCreatedEventMessage event) {
        orderService.handleTicketCreated(event);
    }
}
