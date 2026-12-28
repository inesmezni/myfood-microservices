package com.pi.OrderServices.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Noms des topics + création automatique au démarrage
@Configuration
public class KafkaTopicConfig {

    // Order -> Kitchen (création du ticket) et Restaurant (vérification de la commande)
    public static final String ORDER_CREATED_TOPIC = "order-created";
    // Restaurant -> Order (résultat de la vérification)
    public static final String ORDER_RESPONSE_TOPIC = "order-response-topic";
    // Kitchen -> Order (ticket créé : temps de préparation et de livraison)
    public static final String TICKET_EVENTS_TOPIC = "ticket-events";

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(ORDER_CREATED_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic orderResponseTopic() {
        return TopicBuilder.name(ORDER_RESPONSE_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic ticketEventsTopic() {
        return TopicBuilder.name(TICKET_EVENTS_TOPIC).partitions(1).replicas(1).build();
    }
}
