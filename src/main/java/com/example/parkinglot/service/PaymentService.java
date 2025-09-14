package com.example.parkinglot.service;

import com.example.parkinglot.entity.*;
import com.example.parkinglot.repository.PaymentRepository;
import com.example.parkinglot.repository.TicketRepository;
import com.example.parkinglot.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final TicketRepository ticketRepo;
    private final PricingService pricingService;
    private final ParkingSlotRepository slotRepo;

    public PaymentService(PaymentRepository paymentRepo, TicketRepository ticketRepo, PricingService pricingService, ParkingSlotRepository slotRepo) {
        this.paymentRepo = paymentRepo;
        this.ticketRepo = ticketRepo;
        this.pricingService = pricingService;
        this.slotRepo = slotRepo;
    }

    @Transactional
    public Payment pay(Long ticketId) {
        Ticket ticket = ticketRepo.findById(ticketId).orElseThrow(() -> new IllegalArgumentException("Invalid ticket"));
        if (ticket.getStatus() != TicketStatus.UNPAID) throw new IllegalStateException("Ticket not ready for payment");

        double amount = pricingService.calculateChargeWithFine(ticket);
        Payment p = Payment.builder()
                .ticket(ticket)
                .amount(amount)
                .status(PaymentStatus.SUCCESS)
                .timestamp(LocalDateTime.now())
                .build();
        p = paymentRepo.save(p);

        // mark ticket paid and free slot
        ticket.setStatus(TicketStatus.PAID);
        ticketRepo.save(ticket);

        ParkingSlot slot = ticket.getSlot();
        slot.setStatus(SlotStatus.FREE);
        slotRepo.save(slot);

        // Gate integration placeholder: only open gate after successful payment
        System.out.println("[GATE] Opening gate for ticketId=" + ticket.getId());

        return p;
    }
}