# Smart Parking Lot LLD (Java)

Low-level design implementation for a Smart Parking Lot backend system.

## Features
- Automatic parking spot allocation by vehicle size compatibility
- Vehicle check-in/check-out with ticket generation
- Fee calculation by vehicle type and parked duration
- Real-time availability per floor and vehicle type
- Basic concurrency handling for simultaneous park/unpark operations
- Console-driven menu for manual testing/demo
- Database schema design artifact in `design/schema.sql`

## Tech
- Java (core)
- In-memory data structures

## Project Structure

## 📁 Project Structure

```text
SmartParkingLotLLD/
│
├── src/
│   └── com/
│       └── smartparking/
│           │
│           ├── model/                 # Domain entities
│           │   ├── Vehicle.java
│           │   ├── ParkingSpot.java
│           │   ├── Ticket.java
│           │   ├── ParkingFloor.java
│           │   └── enums/
│           │       ├── VehicleType.java
│           │       └── SpotType.java
│           │
│           ├── service/               # Core business logic
│           │   ├── ParkingService.java
│           │   ├── AllocationService.java
│           │   ├── TicketService.java
│           │   └── ExitService.java
│           │
│           ├── strategy/              # Strategy Pattern (Fee calculation)
│           │   ├── FeeStrategy.java
│           │   ├── HourlyFeeStrategy.java
│           │   ├── DailyFeeStrategy.java
│           │   └── FlatRateStrategy.java
│           │
│           └── console/               # Menu-driven interface
│               ├── ParkingConsoleApp.java
│               └── MenuHandler.java
│
└── design/
    ├── schema.sql                     # Database schema design
    └── notes.md                       # Design decisions & architecture notes
```

## Run
```bash
javac -d out $(find src -name '*.java')
java -cp out com.smartparking.console.Main
```

## Notes
- This submission focuses on LLD and core backend behavior.
- Schema is provided as a design artifact; runtime currently uses in-memory storage.
