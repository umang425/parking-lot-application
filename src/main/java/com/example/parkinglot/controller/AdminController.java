package com.example.parkinglot.controller;

import com.example.parkinglot.entity.ParkingSlot;
import com.example.parkinglot.entity.PricingRule;
import com.example.parkinglot.entity.SlotStatus;
import com.example.parkinglot.repository.ParkingSlotRepository;
import com.example.parkinglot.repository.PricingRuleRepository;
import com.example.parkinglot.repository.TicketRepository;
import com.example.parkinglot.entity.Ticket;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin controller exposed under /parking/v1/admin
 * - manage slots
 * - manage pricing rules
 * - reporting (unpaid tickets)
 */
@RestController
@RequestMapping("/parking/v1/admin")
public class AdminController {

    private final ParkingSlotRepository slotRepo;
    private final PricingRuleRepository pricingRepo;
    private final TicketRepository ticketRepo;

    public AdminController(ParkingSlotRepository slotRepo, PricingRuleRepository pricingRepo, TicketRepository ticketRepo) {
        this.slotRepo = slotRepo;
        this.pricingRepo = pricingRepo;
        this.ticketRepo = ticketRepo;
    }

    @PostMapping("/slots")
    public ResponseEntity<ParkingSlot> addSlot(@RequestBody ParkingSlot slot) {
        slot.setStatus(SlotStatus.FREE);
        return ResponseEntity.ok(slotRepo.save(slot));
    }

    @GetMapping("/slots")
    public ResponseEntity<List<ParkingSlot>> all() {
        return ResponseEntity.ok(slotRepo.findAll());
    }

    @PostMapping("/pricing")
    public ResponseEntity<PricingRule> createOrUpdatePricing(@RequestBody PricingRule rule) {
        return ResponseEntity.ok(pricingRepo.save(rule));
    }

    @GetMapping("/pricing")
    public ResponseEntity<List<PricingRule>> listPricing() {
        return ResponseEntity.ok(pricingRepo.findAll());
    }

    @GetMapping("/unpaid-tickets")
    public ResponseEntity<List<Ticket>> getUnpaidTickets() {
        List<Ticket> unpaid = ticketRepo.findAll().stream()
                .filter(t -> t.getStatus() == com.example.parkinglot.entity.TicketStatus.UNPAID)
                .toList();
        return ResponseEntity.ok(unpaid);
    }
}