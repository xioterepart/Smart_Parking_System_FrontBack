// parking-service/src/main/java/com/example/parkingservice/ParkingServiceApplication.java

package com.example.parkingservice;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import com.example.parkingservice.model.repository.ParkingSlotRepository;
import com.example.parkingservice.model.repository.ParkingRepository;
import com.example.parkingservice.model.Parking;
import com.example.parkingservice.model.ParkingSlot;

@SpringBootApplication(scanBasePackages = "com.example.parkingservice")
@EnableDiscoveryClient
public class ParkingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ParkingServiceApplication.class, args);
    }
    @Bean
    CommandLineRunner init(ParkingRepository parkingRepo, ParkingSlotRepository slotRepo){
        return args -> {
            if (parkingRepo.count() == 0L && slotRepo.count() == 0L) {
                Parking p1 = parkingRepo.save(Parking.builder().nom("Central Park").adresse("1 Main St").capacite(100).build());
                Parking p2 = parkingRepo.save(Parking.builder().nom("West Lot").adresse("99 West Ave").capacite(60).build());

                slotRepo.save(ParkingSlot.builder().location("A1").status(ParkingSlot.SlotStatus.AVAILABLE).parking(p1).build());
                slotRepo.save(ParkingSlot.builder().location("A2").status(ParkingSlot.SlotStatus.AVAILABLE).parking(p1).build());
                slotRepo.save(ParkingSlot.builder().location("B1").status(ParkingSlot.SlotStatus.AVAILABLE).parking(p2).build());
                slotRepo.save(ParkingSlot.builder().location("B2").status(ParkingSlot.SlotStatus.AVAILABLE).parking(p2).build());
            }
        };
    }
}