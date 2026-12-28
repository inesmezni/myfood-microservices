package com.pi.CourtierServices.controllers;

import com.pi.CourtierServices.entities.Courier;
import com.pi.CourtierServices.entities.Location;
import com.pi.CourtierServices.services.CourierService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/couriers")
public class CourierController {

    private final CourierService courierService;

    public CourierController(CourierService courierService) {
        this.courierService = courierService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Courier createCourier(@RequestBody Courier courier) {
        return courierService.createCourier(courier);
    }

    @GetMapping
    public List<Courier> getAll() {
        return courierService.getAllCouriers();
    }

    @GetMapping("/disponibles")
    public List<Courier> getAvailable() {
        return courierService.getAvailableCouriers();
    }

    @GetMapping("/{cin}")
    public Courier getCourier(@PathVariable String cin) {
        return courierService.getCourier(cin);
    }

    @PutMapping("/{cin}/location")
    public Courier updateLocation(@PathVariable String cin, @RequestBody Location location) {
        return courierService.updateLocation(cin, location);
    }

    @PutMapping("/{cin}/disponibilite")
    public Courier updateDisponibilite(@PathVariable String cin, @RequestParam boolean disponible) {
        return courierService.updateDisponibilite(cin, disponible);
    }

    @PutMapping("/{cin}")
    public Courier updateCourier(@PathVariable String cin, @RequestBody Courier courier) {
        return courierService.updateCourier(cin, courier);
    }

    @DeleteMapping("/{cin}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourier(@PathVariable String cin) {
        courierService.deleteCourier(cin);
    }
}