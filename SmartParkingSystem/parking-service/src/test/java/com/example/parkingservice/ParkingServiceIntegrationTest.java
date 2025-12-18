package com.example.parkingservice;

import com.example.parkingservice.model.ParkingSlot;
import com.example.parkingservice.ParkingServiceApplication;
import com.example.parkingservice.model.repository.ParkingRepository;
import com.example.parkingservice.model.repository.ParkingSlotRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ParkingServiceApplication.class)
@AutoConfigureMockMvc
class ParkingServiceIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ParkingRepository parkingRepository;

    @Autowired
    ParkingSlotRepository parkingSlotRepository;

    @Test
    void contextLoads_andSeededDataAccessibleViaEndpoints() throws Exception {
        List<ParkingSlot> slots = parkingSlotRepository.findAll();
        assertThat(slots.size()).isGreaterThanOrEqualTo(4);

        ParkingSlot s = slots.get(0);
        Long slotId = s.getId();
        Long parkingId = s.getParking().getId();

        mvc.perform(get("/api/slots/{id}", slotId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(slotId.intValue())))
                .andExpect(jsonPath("$.parkingId", is(parkingId.intValue())));

        mvc.perform(get("/api/slots").param("parkingId", String.valueOf(parkingId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }
}
