// reservation-service/src/main/java/com/example/reservationservice/controller/ReservationController.java
package com.example.reservationservice.controller;

import com.example.reservationservice.client.ParkingClient;
import com.example.reservationservice.dto.ParkingDTO;
import com.example.reservationservice.dto.ParkingSlotDTO; 
import com.example.reservationservice.client.NotificationClient;
import com.example.reservationservice.dto.EmailRequest;
import com.example.reservationservice.model.Reservation;
import com.example.reservationservice.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private ParkingClient parkingClient;
    @Autowired
    private NotificationClient notificationClient;

    @PostMapping
    public ResponseEntity<Reservation> create(@RequestBody Reservation r) {
        // 1) check parking slot
        log.debug("Create reservation requested: slotId={}, parkingId={}, user={}", r.getSlotId(), r.getParkingId(), r.getUser());
        ParkingSlotDTO slot = null;
        ParkingDTO parking = null;
        try {
            slot = parkingClient.getSlotById(r.getSlotId());
            if (slot != null && slot.parkingId != null) {
                parking = parkingClient.getParkingById(slot.parkingId);
            }
        } catch (Exception e) {
            log.error("Error calling parking-service for slot {}", r.getSlotId(), e);
            return ResponseEntity.badRequest().build();
        }

        if (slot == null) {
            log.warn("Slot not found: id={}", r.getSlotId());
            return ResponseEntity.badRequest().build();
        }

        if (!"AVAILABLE".equals(slot.status)) {
            log.warn("Slot not AVAILABLE: id={}, status={}", r.getSlotId(), slot.status);
            return ResponseEntity.badRequest().build();
        }

        // Ensure reservation is for the correct parking
        if (r.getParkingId() == null) {
            log.debug("Setting reservation parkingId from slot: {}", slot.parkingId);
            r.setParkingId(slot.parkingId);
        } else if (!r.getParkingId().equals(slot.parkingId)) {
            log.warn("ParkingId mismatch: request={}, slot={}", r.getParkingId(), slot.parkingId);
            return ResponseEntity.badRequest().build();
        }

        // 2) mark slot reserved (partial update) - try PATCH, fallback to POST
        log.debug("Updating slot {} to RESERVED", r.getSlotId());
        try {
            parkingClient.patchSlot(r.getSlotId(), java.util.Map.of("status", "RESERVED"));
        } catch (Exception ex) {
            log.warn("PATCH failed for slot {}, falling back to POST /status. Cause: {}", r.getSlotId(), ex.toString());
            try {
                parkingClient.updateSlotStatus(r.getSlotId(), java.util.Map.of("status", "RESERVED"));
            } catch (Exception ex2) {
                log.error("POST status update failed for slot {}", r.getSlotId(), ex2);
                return ResponseEntity.internalServerError().build();
            }
        }

        // 3) save reservation locally
        log.debug("Saving reservation");
        Reservation saved = reservationRepository.save(r);

        // 4) Best-effort: notify user via notification-service (email)
        try {
            String to = r.getUser();
            if (to != null && to.contains("@")) {
                String subject = "Confirmation de réservation";
                String parkingNom = parking != null && parking.getNom() != null ? parking.getNom() : String.valueOf(r.getParkingId());
                String slotName = slot != null && slot.location != null ? slot.location : String.valueOf(r.getSlotId());
                String body = String.format(
                        "Bonjour,%nVotre place %s dans le parking \"%s\" est réservée du %s au %s.%nMerci d'utiliser Smart Parking.",
                        slotName, parkingNom, r.getStartTime(), r.getEndTime());
                notificationClient.sendEmail(new EmailRequest(to, subject, body));
            } else {
                log.debug("Skipping email notification, 'user' is not an email: {}", to);
            }
        } catch (Exception notifyEx) {
            log.warn("Notification failed: {}", notifyEx.toString());
        }

        return ResponseEntity.ok(saved);
    }
}