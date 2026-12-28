package com.pi.DeliveryServices.repositories;

import com.pi.DeliveryServices.entities.Delivery;
import com.pi.DeliveryServices.entities.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    List<Delivery> findByCourierCin(String courierCin);       // livraisons d'un courtier

    List<Delivery> findByOrderId(Long orderId);               // livraison(s) d'une commande

    List<Delivery> findByStatus(DeliveryStatus status);       // livraisons par état

    boolean existsByOrderIdAndStatusNot(Long orderId, DeliveryStatus status);
}