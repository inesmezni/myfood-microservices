package com.pi.RestaurantServices.kafka;

import com.pi.RestaurantServices.messages.OrderCreatedEventMessage;
import com.pi.RestaurantServices.messages.OrderResponseMessage;
import com.pi.RestaurantServices.services.RestaurantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

// Étape 3 : reçoit les commandes publiées par Order dans order-created (aussi lu par Kitchen)
// Étape 4 : renvoie le résultat de la vérification dans order-response-topic
@Component
public class OrderEventListener {

    public static final String ORDER_TOPIC = "order-created";   // topic publié par Order (OrderCreatedEvent)
    public static final String ORDER_RESPONSE_TOPIC = "order-response-topic";

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final RestaurantService restaurantService;
    private final KafkaTemplate<String, OrderResponseMessage> kafkaTemplate;

    public OrderEventListener(RestaurantService restaurantService,
                              KafkaTemplate<String, OrderResponseMessage> kafkaTemplate) {
        this.restaurantService = restaurantService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = ORDER_TOPIC, groupId = "restaurant-service")
    public void onOrderCreated(OrderCreatedEventMessage event) {
        log.info("Commande {} reçue pour le restaurant {}", event.getOrderId(), event.getRestaurantId());

        OrderResponseMessage response = restaurantService.verifierCommande(event);

        kafkaTemplate.send(ORDER_RESPONSE_TOPIC, String.valueOf(event.getOrderId()), response);
        log.info("Réponse envoyée pour la commande {} : disponible={} ({})",
                response.getOrderId(), response.isDisponible(), response.getMessage());
    }
}
