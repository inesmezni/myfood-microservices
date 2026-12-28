package com.pi.OrderServices.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

// Clients HTTP pour les appels SYNCHRONES vers les autres microservices.
@Configuration
public class RestClientConfig {

    // @LoadBalanced : on écrit le NOM du service (http://kitchen-service) au lieu de localhost:8082 ;
    // Spring Cloud demande l'adresse réelle à Eureka (Service Registry).
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    // Builder "normal" (@Primary) : utilisé par le client Eureka lui-même pour joindre
    // http://localhost:8761. Sans lui, Eureka prendrait le builder @LoadBalanced
    // et chercherait un service nommé "localhost".
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}
