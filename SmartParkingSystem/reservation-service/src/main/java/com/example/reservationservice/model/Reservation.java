// reservation-service/src/main/java/com/example/reservationservice/model/Reservation.java
package com.example.reservationservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Long slotId;
    private Long parkingId;
    @Column(name = "\"user\"")
    private String user;
    private String startTime;
    private String endTime;
}
