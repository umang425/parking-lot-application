# Parking Lot System (Spring Boot, Java 17)

## Overview
This project implements a simplified Parking Lot Management System:
- Vehicle entry/exit, ticket generation, slot allocation (nearest-first)
- Payment handling with fines and gate integration placeholder
- RBAC: USER and ADMIN roles (basic in-memory users for demo)
- H2 in-memory DB for persistence, pre-populated on startup via CommandLineRunner

## API Base
All APIs are versioned under `/parking/v1`.

### User APIs (require ROLE_USER or ROLE_ADMIN)
- POST `/parking/v1/user/entry?plateNo={}&type={BIKE|CAR|TRUCK}&owner={}` - creates a ticket
- POST `/parking/v1/user/exit/{ticketId}` - closes ticket and marks UNPAID
- POST `/parking/v1/user/pay/{ticketId}` - pays (includes fines if overdue) and frees slot

### Admin APIs (require ROLE_ADMIN)
- POST `/parking/v1/admin/slots` - add slot
- GET `/parking/v1/admin/slots` - list slots
- POST `/parking/v1/admin/pricing` - create/update pricing rule
- GET `/parking/v1/admin/pricing` - list pricing rules
- GET `/parking/v1/admin/unpaid-tickets` - list unpaid tickets for intervention

## How to run
1. Build & run using Maven:
```
mvn clean package
mvn spring-boot:run
```
2. Default demo users:
- admin / password  (ROLE_ADMIN)
- user / password   (ROLE_USER)

3. H2 console: http://localhost:8080/h2-console (jdbc url in application.properties)

## Testing
Run tests with:
```
mvn test
```

## Notes
- The initializer populates a default multi-story lot on first run (via CommandLineRunner).
- Pricing rules stored in DB; you must create rules for each VehicleType before payments will work.
- Gate integration is a placeholder log message printed on successful payment.

## Security

This project supports both Basic Auth (dev) and OAuth2 (prod).

- **Dev**: use `admin/password` (ROLE_ADMIN) or `user/password` (ROLE_USER)
- **Prod**: configure an OAuth2 provider (see docs/SECURITY_GUIDE.md)

Default profile is `dev`. Switch to `prod` with:
```
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```