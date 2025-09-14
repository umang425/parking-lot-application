package com.example.parkinglot.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * PricingRule represents configurable pricing for a vehicle type.
 * - type: VehicleType (BIKE/CAR/TRUCK)
 * - hourlyRate: rate charged per hour after freeMinutes
 * - freeMinutes: number of free minutes included (e.g., 120 for 2 hours)
 */
@Entity
@Table(name = "pricing_rules", uniqueConstraints = {@UniqueConstraint(columnNames = {"type"})})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PricingRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType type;

    private double hourlyRate;

    private int freeMinutes;
}