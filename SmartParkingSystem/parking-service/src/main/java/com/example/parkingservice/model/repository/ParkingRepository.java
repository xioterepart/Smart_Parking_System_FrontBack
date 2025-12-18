package com.example.parkingservice.model.repository;

import com.example.parkingservice.model.Parking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "parkings")
public interface ParkingRepository extends JpaRepository<Parking, Long> {
}
