package com.pi.RestaurantServices.repositories;

import com.pi.RestaurantServices.entities.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    // Restaurants d'une ville (pour afficher les restaurants proches du client)
    List<Restaurant> findByVilleIgnoreCase(String ville);

    // Restaurants d'une cité
    List<Restaurant> findByCiteIgnoreCase(String cite);
}