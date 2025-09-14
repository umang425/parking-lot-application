# Testing Guide

This file describes the tests included in the project and how to run them.

## Running tests
Execute:
```
mvn test
```

## Included tests
- ParkingLotApplicationTests: integration-style tests that validate:
  - Context loads
  - Park / Exit / Pay flow
  - Duplicate entry prevention
  - Truck cannot occupy car slot
  - Fine application for overdue unpaid tickets

## Notes
Tests use in-memory H2 DB and reset data in @BeforeEach. Pricing rules are created in setup to ensure payments work.