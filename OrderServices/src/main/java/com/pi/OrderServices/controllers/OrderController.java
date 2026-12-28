package com.pi.OrderServices.controllers;

import com.pi.OrderServices.entities.Order;
import com.pi.OrderServices.services.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping                       // createOrder
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@RequestBody Order order) {
        return orderService.createOrder(order);
    }

    @PutMapping("/{id}/cancel")        // cancelOrder
    public Order cancelOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }


    @PutMapping("/{id}")               // reviseOrder
    public Order reviseOrder(@PathVariable Long id, @RequestBody Order order) {
        return orderService.reviseOrder(id, order);
    }

    @GetMapping
    public List<Order> getAll() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable Long id) {
        return orderService.getOrder(id);
    }
}