package com.example.reservationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) for parking slot information.
 * Extracted from ParkingClient to resolve Feign client bean definition errors.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlotDTO {
    public Long id;
    public String location;
    public String status;
    public Long parkingId;
}