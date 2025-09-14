package com.example.parkinglot.service;

import com.example.parkinglot.entity.*;
import com.example.parkinglot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * ParkingService handles vehicle entry, exit and ticket lifecycle.
 */
@Service
public class ParkingService {

    private final ParkingSlotRepository slotRepo;
    private final VehicleRepository vehicleRepo;
    private final TicketRepository ticketRepo;

    public ParkingService(ParkingSlotRepository slotRepo, VehicleRepository vehicleRepo, TicketRepository ticketRepo) {
        this.slotRepo = slotRepo;
        this.vehicleRepo = vehicleRepo;
        this.ticketRepo = ticketRepo;
    }

    @Transactional
    public Ticket parkVehicle(String plateNo, VehicleType vtype, String owner) {
        // prevent duplicate active or unpaid ticket for same plate
        boolean hasActiveOrUnpaid = ticketRepo.findAll().stream()
                .anyMatch(t -> t.getVehicle().getPlateNo().equals(plateNo)
                        && (t.getStatus() == TicketStatus.ACTIVE || t.getStatus() == TicketStatus.UNPAID));
        if (hasActiveOrUnpaid) throw new IllegalStateException("Vehicle cannot re-enter until dues are cleared or active ticket closed");

        Optional<Vehicle> existingVehicle = vehicleRepo.findByPlateNo(plateNo);
        Vehicle vehicle = existingVehicle.orElseGet(() -> vehicleRepo.save(Vehicle.builder().plateNo(plateNo).type(vtype).owner(owner).build()));

        // find free slot matching vehicle type
        SlotType slotType = SlotType.valueOf(vtype.name());
        List<ParkingSlot> candidates = slotRepo.findFreeSlotsForTypeForUpdate(slotType);
        if (candidates.isEmpty()) throw new IllegalStateException("No free slot available for type: " + vtype);

        ParkingSlot chosen = candidates.get(0); // nearest by floor + id ordering
        chosen.setStatus(SlotStatus.OCCUPIED);
        slotRepo.save(chosen);

        Ticket ticket = Ticket.builder()
                .vehicle(vehicle)
                .slot(chosen)
                .entryTime(LocalDateTime.now())
                .status(TicketStatus.ACTIVE)
                .build();
        ticket = ticketRepo.save(ticket);
        return ticket;
    }

    @Transactional
    public Ticket closeTicketAndGenerateReceipt(Long ticketId) {
        Ticket ticket = ticketRepo.findById(ticketId).orElseThrow(() -> new IllegalArgumentException("Invalid ticket id"));
        if (ticket.getStatus() != TicketStatus.ACTIVE) throw new IllegalStateException("Ticket not active");

        ticket.setExitTime(LocalDateTime.now());
        ticket.setStatus(TicketStatus.UNPAID);
        ticketRepo.save(ticket);
        return ticket;
    }

    @Transactional
    public void freeSlotAfterPayment(Long ticketId) {
        Ticket ticket = ticketRepo.findById(ticketId).orElseThrow();
        ParkingSlot slot = ticket.getSlot();
        slot.setStatus(SlotStatus.FREE);
        ticket.setStatus(TicketStatus.PAID);
        ticketRepo.save(ticket);
        slotRepo.save(slot);
    }
}