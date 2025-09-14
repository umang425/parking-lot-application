package com.example.parkinglot.controller;

import com.example.parkinglot.entity.Payment;
import com.example.parkinglot.entity.Ticket;
import com.example.parkinglot.entity.VehicleType;
import com.example.parkinglot.service.ParkingService;
import com.example.parkinglot.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parking/v1/user")
public class ParkingController {

    private final ParkingService parkingService;
    private final PaymentService paymentService;

    public ParkingController(ParkingService parkingService, PaymentService paymentService) {
        this.parkingService = parkingService;
        this.paymentService = paymentService;
    }

    @PostMapping("/entry")
    public ResponseEntity<Ticket> entry(@RequestParam String plateNo, @RequestParam VehicleType type, @RequestParam(required=false) String owner) {
        Ticket t = parkingService.parkVehicle(plateNo, type, owner);
        return ResponseEntity.ok(t);
    }

    @PostMapping("/exit/{ticketId}")
    public ResponseEntity<Ticket> exit(@PathVariable Long ticketId) {
        Ticket t = parkingService.closeTicketAndGenerateReceipt(ticketId);
        return ResponseEntity.ok(t);
    }

    @PostMapping("/pay/{ticketId}")
    public ResponseEntity<Payment> pay(@PathVariable Long ticketId) {
        Payment p = paymentService.pay(ticketId);
        return ResponseEntity.ok(p);
    }
}