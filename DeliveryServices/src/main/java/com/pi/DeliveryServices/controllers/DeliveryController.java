package com.pi.DeliveryServices.controllers;

import com.pi.DeliveryServices.entities.Delivery;
import com.pi.DeliveryServices.entities.DeliveryStatus;
import com.pi.DeliveryServices.services.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Delivery createDelivery(@RequestBody Delivery delivery) {
        return deliveryService.createDelivery(delivery);
    }

    @PutMapping("/{id}/assign")
    public Delivery assignCourier(@PathVariable Long id, @RequestParam String courierCin) {
        return deliveryService.assignCourier(id, courierCin);
    }

    @PutMapping("/{id}/pickup")
    public Delivery pickup(@PathVariable Long id) {
        return deliveryService.pickupDelivery(id);
    }

    @PutMapping("/{id}/deliver")
    public Delivery deliver(@PathVariable Long id) {
        return deliveryService.deliverDelivery(id);
    }

    @PutMapping("/{id}/cancel")
    public Delivery cancel(@PathVariable Long id) {
        return deliveryService.cancelDelivery(id);
    }

    @GetMapping
    public List<Delivery> getAll() {
        return deliveryService.getAllDeliveries();
    }

    @GetMapping("/{id}")
    public Delivery getDelivery(@PathVariable Long id) {
        return deliveryService.getDelivery(id);
    }

    @GetMapping("/courier/{cin}")
    public List<Delivery> getByCourier(@PathVariable String cin) {
        return deliveryService.getByCourier(cin);
    }

    @GetMapping("/order/{orderId}")
    public List<Delivery> getByOrder(@PathVariable Long orderId) {
        return deliveryService.getByOrder(orderId);
    }

    @GetMapping("/status/{status}")
    public List<Delivery> getByStatus(@PathVariable DeliveryStatus status) {
        return deliveryService.getByStatus(status);
    }
}