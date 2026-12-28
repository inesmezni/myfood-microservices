package com.pi.OrderServices.repositories;

import com.pi.OrderServices.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}