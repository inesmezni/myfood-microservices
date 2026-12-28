package com.pi.DeliveryServices.services;

import com.pi.DeliveryServices.entities.Delivery;
import com.pi.DeliveryServices.entities.DeliveryStatus;
import com.pi.DeliveryServices.repositories.DeliveryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    public DeliveryService(DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    // createDelivery : créer une livraison pour une commande
    public Delivery createDelivery(Delivery request) {
        if (request.getOrderId() == null || request.getDeliveryAdress() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "orderId et deliveryAdress sont obligatoires");
        }
        // Une commande ne peut avoir qu'une seule livraison active
        if (deliveryRepository.existsByOrderIdAndStatusNot(request.getOrderId(), DeliveryStatus.canceled)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une livraison existe déjà pour la commande " + request.getOrderId());
        }
        Delivery delivery = new Delivery();
        delivery.setOrderId(request.getOrderId());
        delivery.setRestaurantId(request.getRestaurantId());
        delivery.setDeliveryAdress(request.getDeliveryAdress());
        delivery.setStatus(DeliveryStatus.created);
        return deliveryRepository.save(delivery);
    }

    // assignCourier : affecter un courtier à la livraison
    public Delivery assignCourier(Long id, String courierCin) {
        Delivery delivery = getDelivery(id);
        checkStatus(delivery, DeliveryStatus.created);
        if (courierCin == null || courierCin.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "courierCin est obligatoire");
        }
        delivery.setCourierCin(courierCin);
        delivery.setAssignedTime(LocalDateTime.now());
        delivery.setStatus(DeliveryStatus.assigned);
        return deliveryRepository.save(delivery);
    }

    // pickupDelivery : le courtier récupère la commande au restaurant
    public Delivery pickupDelivery(Long id) {
        Delivery delivery = getDelivery(id);
        checkStatus(delivery, DeliveryStatus.assigned);
        delivery.setPickedUpTime(LocalDateTime.now());
        delivery.setStatus(DeliveryStatus.pickedUp);
        return deliveryRepository.save(delivery);
    }

    // deliverDelivery : la commande est remise au client
    public Delivery deliverDelivery(Long id) {
        Delivery delivery = getDelivery(id);
        checkStatus(delivery, DeliveryStatus.pickedUp);
        delivery.setDeliveredTime(LocalDateTime.now());
        delivery.setStatus(DeliveryStatus.delivered);
        return deliveryRepository.save(delivery);
    }

    // cancelDelivery : annulation (impossible après récupération)
    public Delivery cancelDelivery(Long id) {
        Delivery delivery = getDelivery(id);
        if (delivery.getStatus() != DeliveryStatus.created
                && delivery.getStatus() != DeliveryStatus.assigned) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Impossible d'annuler une livraison à l'état " + delivery.getStatus());
        }
        delivery.setStatus(DeliveryStatus.canceled);
        return deliveryRepository.save(delivery);
    }

    @Transactional(readOnly = true)
    public Delivery getDelivery(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Livraison " + id + " introuvable"));
    }

    @Transactional(readOnly = true)
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Delivery> getByCourier(String courierCin) {
        return deliveryRepository.findByCourierCin(courierCin);
    }

    @Transactional(readOnly = true)
    public List<Delivery> getByOrder(Long orderId) {
        return deliveryRepository.findByOrderId(orderId);
    }

    @Transactional(readOnly = true)
    public List<Delivery> getByStatus(DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }

    private void checkStatus(Delivery delivery, DeliveryStatus expected) {
        if (delivery.getStatus() != expected) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La livraison " + delivery.getId() + " est à l'état " + delivery.getStatus()
                            + " (attendu : " + expected + ")");
        }
    }
}