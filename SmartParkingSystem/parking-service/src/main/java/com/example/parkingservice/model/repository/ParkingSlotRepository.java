// parking-service/src/main/java/com/example/parkingservice/repository/ParkingSlotRepository.java

package com.example.parkingservice.model.repository;

import com.example.parkingservice.model.ParkingSlot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import java.util.List;

@RepositoryRestResource(path = "parkingSlots")
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    List<ParkingSlot> findByParking_Id(Long parkingId);
}