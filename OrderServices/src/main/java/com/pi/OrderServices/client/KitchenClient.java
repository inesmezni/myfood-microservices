package com.pi.OrderServices.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// Appels REST SYNCHRONES de Order vers Kitchen (via Eureka)
@Component
public class KitchenClient {

    private final RestClient restClient;

    public KitchenClient(@LoadBalanced RestClient.Builder builder) {
        // "kitchen-service" = spring.application.name du microservice Kitchen
        this.restClient = builder.baseUrl("http://kitchen-service").build();
    }

    // GET /tickets/count?restaurantId=X&state=accepted : Order ATTEND la réponse avant de continuer
    public long countTickets(Long restaurantId, String state) {
        Long count = restClient.get()
                .uri(uri -> uri.path("/tickets/count")
                        .queryParam("restaurantId", restaurantId)
                        .queryParam("state", state)
                        .build())
                .retrieve()
                .body(Long.class);
        return count != null ? count : 0L;
    }
}
