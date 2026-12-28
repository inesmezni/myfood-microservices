package com.pi.RestaurantServices.repositories;

import com.pi.RestaurantServices.entities.Menu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuRepository extends JpaRepository<Menu, Long> {
}