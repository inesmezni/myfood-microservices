package com.pi.CourtierServices.repositories;

import com.pi.CourtierServices.entities.Courier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourierRepository extends JpaRepository<Courier, String> {

    List<Courier> findByDisponibleTrue();   // courtiers disponibles
}