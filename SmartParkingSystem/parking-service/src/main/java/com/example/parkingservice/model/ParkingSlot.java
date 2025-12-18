// parking-service/src/main/java/com/example/parkingservice/model/ParkingSlot.java

package com.example.parkingservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "parking_slots")
public class ParkingSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String location;
    @Enumerated(EnumType.STRING)
    private SlotStatus status;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "parking_id")
    private Parking parking;

    public enum SlotStatus {AVAILABLE, RESERVED}
}