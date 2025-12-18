package com.example.reservationservice.client;

import com.example.reservationservice.dto.ParkingDTO;
import com.example.reservationservice.dto.ParkingSlotDTO; 
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "parking-service")
public interface ParkingClient {
    @GetMapping("/api/slots/{id}")
    ParkingSlotDTO getSlotById(@PathVariable("id") Long id); 


    @GetMapping("/api/parkings/{id}")
    ParkingDTO getParkingById(@PathVariable("id") Long id);

    // Patch slot state
    @PatchMapping("/api/slots/{id}")
    void patchSlot(@PathVariable("id") Long id, @RequestBody Object body);

    // Fallback: POST endpoint for environments where PATCH is blocked by HTTP client
    @PostMapping("/api/slots/{id}/status")
    void updateSlotStatus(@PathVariable("id") Long id, @RequestBody Object body);

    // NOTE: The nested ParkingSlotDTO class was moved to com.example.reservationservice.dto.ParkingSlotDTO
    // to resolve a BeanDefinitionStoreException during application startup.
}