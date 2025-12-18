package com.example.parkingservice.api;

import com.example.parkingservice.model.ParkingSlot;
import com.example.parkingservice.model.Parking;
import com.example.parkingservice.model.repository.ParkingRepository;
import com.example.parkingservice.model.repository.ParkingSlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ParkingController {
    private static final Logger log = LoggerFactory.getLogger(ParkingController.class);
    private final ParkingRepository parkingRepository;
    private final ParkingSlotRepository slotRepository;

    public ParkingController(ParkingRepository parkingRepository, ParkingSlotRepository slotRepository) {
        this.parkingRepository = parkingRepository;
        this.slotRepository = slotRepository;
        }

    @GetMapping("/slots/{id}")
    public ResponseEntity<SlotDTO> getSlot(@PathVariable("id") Long id) {
        Optional<ParkingSlot> maybe = slotRepository.findById(id);
        if (maybe.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ParkingSlot slot = maybe.get();
        try {
            log.debug("Fetched slot: id={}, location={}, status={}, parkingId={}",
                    slot.getId(), slot.getLocation(),
                    slot.getStatus() != null ? slot.getStatus().name() : null,
                    slot.getParking() != null ? slot.getParking().getId() : null);
        } catch (Exception e) {
            log.error("Error accessing slot fields before DTO mapping", e);
        }
        SlotDTO dto = SlotDTO.fromEntity(slot);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/slots")
    public List<SlotDTO> listSlotsByParking(@RequestParam("parkingId") Long parkingId) {
        return slotRepository.findByParking_Id(parkingId)
                .stream()
                .map(SlotDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public static class SlotPatch {
        public String status;
    }

    @PatchMapping("/slots/{id}")
    public ResponseEntity<Void> patchSlot(@PathVariable("id") Long id, @RequestBody SlotPatch patch) {
        Optional<ParkingSlot> maybe = slotRepository.findById(id);
        if (maybe.isEmpty()) return ResponseEntity.notFound().build();
        ParkingSlot slot = maybe.get();
        if (patch.status != null) {
            try {
                slot.setStatus(ParkingSlot.SlotStatus.valueOf(patch.status.toUpperCase()));
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().build();
            }
        }
        slotRepository.save(slot);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/slots/{id}/status")
    public ResponseEntity<Void> updateSlotStatus(@PathVariable("id") Long id, @RequestBody SlotPatch patch) {
        return patchSlot(id, patch);
    }
}
