# Entity Overview

Detailed description of domain entities and enum states.

## Vehicle
- id: PK
- plateNo: unique vehicle plate
- type: VehicleType (BIKE/CAR/TRUCK)
- owner: optional

## VehicleType
- BIKE, CAR, TRUCK

## ParkingSlot
- id, floor, slotCode, type (SlotType), status (SlotStatus)

## SlotType
- BIKE, CAR, TRUCK

## SlotStatus
- FREE, OCCUPIED, RESERVED

## Ticket
- id, vehicle (FK), slot (FK), entryTime, exitTime, status (TicketStatus)

## TicketStatus
- ACTIVE: vehicle inside and occupying slot
- UNPAID: exit happened but payment pending
- PAID: payment complete and slot freed

## Payment & PaymentStatus
- Payment holds amount and status: SUCCESS / FAILED / PENDING