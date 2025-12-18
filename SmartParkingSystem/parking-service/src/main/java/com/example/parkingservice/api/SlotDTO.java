package com.example.parkingservice.api;

import com.example.parkingservice.model.ParkingSlot;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SlotDTO {
    private Long id;
    private String location;
    private String status;
    private Long parkingId;

    public static SlotDTO fromEntity(ParkingSlot slot) {
        return new SlotDTO(
                slot.getId(),
                slot.getLocation(),
                slot.getStatus() != null ? slot.getStatus().name() : null,
                slot.getParking() != null ? slot.getParking().getId() : null
        );
    }
}
