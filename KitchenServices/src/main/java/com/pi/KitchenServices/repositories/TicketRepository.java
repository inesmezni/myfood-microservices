package com.pi.KitchenServices.repositories;

import com.pi.KitchenServices.entities.Ticket;
import com.pi.KitchenServices.entities.TicketState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByRestaurantId(Long restaurantId);

    // Nombre de tickets d'un restaurant dans un état donné (contrôle de charge)
    long countByRestaurantIdAndState(Long restaurantId, TicketState state);

    // Ticket déjà créé pour une commande (évite les doublons si l'événement est relu)
    Optional<Ticket> findByOrderId(Long orderId);
}
