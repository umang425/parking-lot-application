package com.example.parkinglot.init;

import com.example.parkinglot.entity.*;
import com.example.parkinglot.repository.ParkingSlotRepository;
import com.example.parkinglot.repository.PricingRuleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataInitializer populates default multi-story parking slots and pricing rules on startup when DB is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ParkingSlotRepository slotRepo;
    private final PricingRuleRepository pricingRepo;

    public DataInitializer(ParkingSlotRepository slotRepo, PricingRuleRepository pricingRepo) {
        this.slotRepo = slotRepo;
        this.pricingRepo = pricingRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        if (slotRepo.count() == 0) {
            // Floor 1 - CAR slots
            slotRepo.save(ParkingSlot.builder().floor(1).slotCode("A1").type(SlotType.CAR).status(SlotStatus.FREE).build());
            slotRepo.save(ParkingSlot.builder().floor(1).slotCode("A2").type(SlotType.CAR).status(SlotStatus.FREE).build());
            slotRepo.save(ParkingSlot.builder().floor(1).slotCode("A3").type(SlotType.CAR).status(SlotStatus.FREE).build());

            // Floor 1 - BIKE slots
            slotRepo.save(ParkingSlot.builder().floor(1).slotCode("B1").type(SlotType.BIKE).status(SlotStatus.FREE).build());
            slotRepo.save(ParkingSlot.builder().floor(1).slotCode("B2").type(SlotType.BIKE).status(SlotStatus.FREE).build());

            // Floor 2 - CAR slots
            slotRepo.save(ParkingSlot.builder().floor(2).slotCode("C1").type(SlotType.CAR).status(SlotStatus.FREE).build());
            slotRepo.save(ParkingSlot.builder().floor(2).slotCode("C2").type(SlotType.CAR).status(SlotStatus.FREE).build());

            // Floor 2 - TRUCK slots
            slotRepo.save(ParkingSlot.builder().floor(2).slotCode("D1").type(SlotType.TRUCK).status(SlotStatus.FREE).build());
            slotRepo.save(ParkingSlot.builder().floor(2).slotCode("D2").type(SlotType.TRUCK).status(SlotStatus.FREE).build());

            System.out.println("[INIT] Parking slots initialized in DB");
        } else {
            System.out.println("[INIT] Parking slots already present, skipping initialization");
        }

        if (pricingRepo.count() == 0) {
            pricingRepo.save(PricingRule.builder().type(VehicleType.CAR).hourlyRate(20.0).freeMinutes(120).build());
            pricingRepo.save(PricingRule.builder().type(VehicleType.BIKE).hourlyRate(10.0).freeMinutes(120).build());
            pricingRepo.save(PricingRule.builder().type(VehicleType.TRUCK).hourlyRate(50.0).freeMinutes(120).build());
            System.out.println("[INIT] Pricing rules initialized in DB");
        } else {
            System.out.println("[INIT] Pricing rules already present, skipping initialization");
        }
    }
}