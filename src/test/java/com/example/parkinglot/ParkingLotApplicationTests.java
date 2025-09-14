package com.example.parkinglot;

import com.example.parkinglot.entity.*;
import com.example.parkinglot.repository.ParkingSlotRepository;
import com.example.parkinglot.repository.PricingRuleRepository;
import com.example.parkinglot.repository.TicketRepository;
import com.example.parkinglot.service.ParkingService;
import com.example.parkinglot.service.PaymentService;
import com.example.parkinglot.service.PricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class ParkingLotApplicationTests {

    @Autowired
    ParkingService parkingService;

    @Autowired
    PaymentService paymentService;

    @Autowired
    ParkingSlotRepository slotRepo;

    @Autowired
    TicketRepository ticketRepo;

    @Autowired
    PricingRuleRepository pricingRepo;

    @Autowired
    PricingService pricingService;

    @BeforeEach
    void setup() {
        ticketRepo.deleteAll();
        slotRepo.deleteAll();
        pricingRepo.deleteAll();

        // initialize pricing rules for tests
        pricingRepo.save(PricingRule.builder().type(VehicleType.CAR).hourlyRate(20.0).freeMinutes(120).build());
        pricingRepo.save(PricingRule.builder().type(VehicleType.BIKE).hourlyRate(10.0).freeMinutes(120).build());
        pricingRepo.save(PricingRule.builder().type(VehicleType.TRUCK).hourlyRate(50.0).freeMinutes(120).build());

        // create slots for testing
        slotRepo.save(ParkingSlot.builder().floor(1).slotCode("A1").type(SlotType.CAR).status(SlotStatus.FREE).build());
        slotRepo.save(ParkingSlot.builder().floor(1).slotCode("A2").type(SlotType.CAR).status(SlotStatus.FREE).build());
        slotRepo.save(ParkingSlot.builder().floor(2).slotCode("B1").type(SlotType.TRUCK).status(SlotStatus.FREE).build());
    }

    @Test
    void contextLoads() {
        assertThat(parkingService).isNotNull();
    }

    @Test
    @Transactional
    void parkAndExitFlow() {
        Ticket t = parkingService.parkVehicle("KA01AB0001", VehicleType.CAR, "TestOwner");
        assertThat(t).isNotNull();
        assertThat(t.getStatus()).isEqualTo(TicketStatus.ACTIVE);
        assertThat(t.getSlot().getStatus()).isEqualTo(SlotStatus.OCCUPIED);

        Ticket closed = parkingService.closeTicketAndGenerateReceipt(t.getId());
        assertThat(closed.getStatus()).isEqualTo(TicketStatus.UNPAID);
    }

    @Test
    void duplicateEntryBlocked() {
        parkingService.parkVehicle("KA01AB0002", VehicleType.CAR, "Owner1");
        assertThatThrownBy(() -> parkingService.parkVehicle("KA01AB0002", VehicleType.CAR, "Owner1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot re-enter"); 
    }

    @Test
    void truckCannotUseCarSlot() {
        assertThatThrownBy(() -> parkingService.parkVehicle("KA01TRK001", VehicleType.TRUCK, "TruckOwner"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No free slot available"); 
    }

    @Test
    void fineAppliedForOverdueUnpaid() {
        Ticket t = parkingService.parkVehicle("KA01AB0003", VehicleType.CAR, "LatePayer");
        parkingService.closeTicketAndGenerateReceipt(t.getId());

        // simulate overdue by setting exitTime in past
        Ticket ticket = ticketRepo.findById(t.getId()).get();
        ticket.setExitTime(LocalDateTime.now().minusHours(3));
        ticket.setStatus(TicketStatus.UNPAID);
        ticketRepo.save(ticket);

        Payment p = paymentService.pay(ticket.getId());
        assertThat(p.getAmount()).isGreaterThan(0);
        assertThat(p.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
    }
}