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
- `src/com/smartparking/model` - domain entities
- `src/com/smartparking/service` - parking orchestration and allocation
- `src/com/smartparking/strategy` - fee strategies
- `src/com/smartparking/console` - menu-driven entry point
- `design/schema.sql` - database schema design
- `design/notes.md` - design notes

## Run
```bash
javac -d out $(find src -name '*.java')
java -cp out com.smartparking.console.Main
```

## Notes
- This submission focuses on LLD and core backend behavior.
- Schema is provided as a design artifact; runtime currently uses in-memory storage.
