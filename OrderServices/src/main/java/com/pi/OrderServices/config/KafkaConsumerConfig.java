package com.pi.OrderServices.config;

import com.pi.OrderServices.messages.OrderResponseMessage;
import com.pi.OrderServices.messages.TicketCreatedEventMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;

import java.util.HashMap;
import java.util.Map;

// Consumers :
//  - OrderResponseMessage      depuis order-response-topic (Restaurant)
//  - TicketCreatedEventMessage depuis ticket-events        (Kitchen)
@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value(value = "${spring.kafka.bootstrap-servers}")
    private String bootstrapAddress;

    @Value(value = "${spring.kafka.consumer.group-id}")
    private String groupId;

    // Propriétés communes ; seul le type du JSON reçu change d'un topic à l'autre
    private <T> ConsumerFactory<String, T> buildConsumerFactory(Class<T> type) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JacksonJsonDeserializer.class);
        props.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE, type);
        props.put(JacksonJsonDeserializer.USE_TYPE_INFO_HEADERS, false);
        props.put(JacksonJsonDeserializer.TRUSTED_PACKAGES, "*");
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConsumerFactory<String, OrderResponseMessage> consumerFactory() {
        return buildConsumerFactory(OrderResponseMessage.class);
    }

    // Factory par défaut (utilisée par OrderResponseListener)
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderResponseMessage> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, OrderResponseMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }

    // Factory dédiée au topic ticket-events (utilisée par TicketEventListener)
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TicketCreatedEventMessage> ticketListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, TicketCreatedEventMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(buildConsumerFactory(TicketCreatedEventMessage.class));
        return factory;
    }
}
