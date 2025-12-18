package com.example.parkingservice.api;

import com.example.parkingservice.model.ParkingSlot;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlotDTOTest {

    @Test
    void fromEntity_handlesNulls() {
        ParkingSlot slot = ParkingSlot.builder()
                .id(1L)
                .location("A1")
                .status(null)
                .parking(null)
                .build();

        SlotDTO dto = SlotDTO.fromEntity(slot);
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getLocation()).isEqualTo("A1");
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getParkingId()).isNull();
    }
}
