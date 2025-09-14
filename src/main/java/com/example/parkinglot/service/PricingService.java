package com.example.parkinglot.service;

import com.example.parkinglot.entity.PricingRule;
import com.example.parkinglot.entity.Ticket;
import com.example.parkinglot.entity.TicketStatus;
import com.example.parkinglot.entity.VehicleType;
import com.example.parkinglot.repository.PricingRuleRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class PricingService {

    private final PricingRuleRepository ruleRepo;
    // configurable fine per overdue hour; for demo set to 50.0
    private final double finePerHour = 50.0;

    public PricingService(PricingRuleRepository ruleRepo) {
        this.ruleRepo = ruleRepo;
    }

    /**
     * Calculate base parking charge based on pricing rules stored in DB.
     */
    public double calculateCharge(VehicleType type, LocalDateTime entry, LocalDateTime exit) {
        PricingRule rule = ruleRepo.findByType(type)
                .orElseThrow(() -> new IllegalStateException("No pricing rule defined for type: " + type));
        long minutes = Duration.between(entry, exit).toMinutes();
        if (minutes <= rule.getFreeMinutes()) return 0.0;
        long hours = (minutes - rule.getFreeMinutes() + 59) / 60; // round up
        return hours * rule.getHourlyRate();
    }

    /**
     * Calculate total charge including fines for overdue unpaid tickets.
     * If ticket is UNPAID and exitTime is set, compute overdue hours between exitTime and now.
     */
    public double calculateChargeWithFine(Ticket ticket) {
        double base = calculateCharge(ticket.getVehicle().getType(), ticket.getEntryTime(), ticket.getExitTime());
        if (ticket.getStatus() == TicketStatus.UNPAID && ticket.getExitTime() != null) {
            long overdueHours = Duration.between(ticket.getExitTime(), LocalDateTime.now()).toHours();
            if (overdueHours > 0) {
                base += overdueHours * finePerHour;
            }
        }
        return base;
    }
}