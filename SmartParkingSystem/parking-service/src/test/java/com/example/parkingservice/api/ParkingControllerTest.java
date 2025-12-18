package com.example.parkingservice.api;

import com.example.parkingservice.model.Parking;
import com.example.parkingservice.model.ParkingSlot;
import com.example.parkingservice.model.repository.ParkingRepository;
import com.example.parkingservice.model.repository.ParkingSlotRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ParkingController.class)
class ParkingControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    ParkingRepository parkingRepository;

    @MockBean
    ParkingSlotRepository parkingSlotRepository;

    @Test
    void getSlot_ok() throws Exception {
        Parking parking = Parking.builder().id(10L).nom("Central Park").build();
        ParkingSlot slot = ParkingSlot.builder()
                .id(1L)
                .location("A1")
                .status(ParkingSlot.SlotStatus.AVAILABLE)
                .parking(parking)
                .build();
        when(parkingSlotRepository.findById(1L)).thenReturn(Optional.of(slot));

        mvc.perform(get("/api/slots/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.location", is("A1")))
                .andExpect(jsonPath("$.status", is("AVAILABLE")))
                .andExpect(jsonPath("$.parkingId", is(10)));
    }

    @Test
    void getSlot_notFound() throws Exception {
        when(parkingSlotRepository.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(get("/api/slots/99")).andExpect(status().isNotFound());
    }

    @Test
    void listSlotsByParking_ok() throws Exception {
        Parking parking = Parking.builder().id(10L).build();
        ParkingSlot s1 = ParkingSlot.builder().id(1L).location("A1").status(ParkingSlot.SlotStatus.AVAILABLE).parking(parking).build();
        ParkingSlot s2 = ParkingSlot.builder().id(2L).location("A2").status(ParkingSlot.SlotStatus.RESERVED).parking(parking).build();
        when(parkingSlotRepository.findByParking_Id(10L)).thenReturn(Arrays.asList(s1, s2));

        mvc.perform(get("/api/slots").param("parkingId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].parkingId", is(10)));
    }

    static class PatchBody { public String status; PatchBody(String s){this.status=s;} }

    @Test
    void patchSlot_validStatus_noContent() throws Exception {
        ParkingSlot slot = ParkingSlot.builder().id(5L).location("X1").status(ParkingSlot.SlotStatus.AVAILABLE).build();
        when(parkingSlotRepository.findById(5L)).thenReturn(Optional.of(slot));
        when(parkingSlotRepository.save(any(ParkingSlot.class))).thenAnswer(inv -> inv.getArgument(0));

        PatchBody body = new PatchBody("reserved");
        mvc.perform(patch("/api/slots/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNoContent());

        verify(parkingSlotRepository).save(argThat(s -> s.getStatus() == ParkingSlot.SlotStatus.RESERVED));
    }

    @Test
    void patchSlot_invalidStatus_badRequest() throws Exception {
        ParkingSlot slot = ParkingSlot.builder().id(6L).location("X2").status(ParkingSlot.SlotStatus.AVAILABLE).build();
        when(parkingSlotRepository.findById(6L)).thenReturn(Optional.of(slot));
        PatchBody body = new PatchBody("not_a_status");

        mvc.perform(patch("/api/slots/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());

        verify(parkingSlotRepository, never()).save(any());
    }
}
