package com.pi.CourtierServices.services;

import com.pi.CourtierServices.entities.Courier;
import com.pi.CourtierServices.entities.Location;
import com.pi.CourtierServices.repositories.CourierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CourierService {

    private final CourierRepository courierRepository;

    public CourierService(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    // createCourier : ajouter un courtier
    public Courier createCourier(Courier request) {
        if (request.getCin() == null || request.getCin().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le CIN est obligatoire");
        }
        if (courierRepository.existsById(request.getCin())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un courtier avec le CIN " + request.getCin() + " existe déjà");
        }
        Courier courier = new Courier();
        courier.setCin(request.getCin());
        courier.setNom(request.getNom());
        courier.setTelephone(request.getTelephone());
        courier.setDisponible(request.getDisponible() != null ? request.getDisponible() : true);

        if (request.getLocation() != null) {
            courier.setLocation(new Location(
                    request.getLocation().getLongitude(),
                    request.getLocation().getLatitude()));
        }
        return courierRepository.save(courier);
    }

    // updateLocation : changer la localisation du courtier à chaque nouvelle livraison
    public Courier updateLocation(String cin, Location newLocation) {
        Courier courier = getCourier(cin);
        if (newLocation.getLongitude() == null || newLocation.getLatitude() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "longitude et latitude sont obligatoires");
        }
        if (courier.getLocation() == null) {
            courier.setLocation(new Location(newLocation.getLongitude(), newLocation.getLatitude()));
        } else {
            courier.getLocation().setLongitude(newLocation.getLongitude());
            courier.getLocation().setLatitude(newLocation.getLatitude());
        }
        return courierRepository.save(courier);
    }

    // updateDisponibilite : disponible / indisponible
    public Courier updateDisponibilite(String cin, boolean disponible) {
        Courier courier = getCourier(cin);
        courier.setDisponible(disponible);
        return courierRepository.save(courier);
    }

    // updateCourier : modifier nom / téléphone
    public Courier updateCourier(String cin, Courier request) {
        Courier courier = getCourier(cin);
        if (request.getNom() != null) courier.setNom(request.getNom());
        if (request.getTelephone() != null) courier.setTelephone(request.getTelephone());
        return courierRepository.save(courier);
    }

    // deleteCourier : supprimer un courtier
    public void deleteCourier(String cin) {
        courierRepository.delete(getCourier(cin));
    }

    @Transactional(readOnly = true)
    public Courier getCourier(String cin) {
        return courierRepository.findById(cin)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Courtier " + cin + " introuvable"));
    }

    @Transactional(readOnly = true)
    public List<Courier> getAllCouriers() {
        return courierRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Courier> getAvailableCouriers() {
        return courierRepository.findByDisponibleTrue();
    }
}