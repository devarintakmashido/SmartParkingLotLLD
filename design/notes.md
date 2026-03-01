# Smart Parking Lot Design Notes

## Functional coverage
- Check-in: assigns first compatible available spot using nearest-floor-first.
- Check-out: records exit time, frees spot, and returns computed fee.
- Fee calculation: vehicle-specific hourly rate with minimum 1 hour billing.
- Real-time availability: free/occupied counts per floor and vehicle type.
- Concurrency: synchronized service operations prevent double assignment.

## Allocation algorithm
1. Iterate floors in ascending order (nearest-first).
2. On each floor, use compatible spot priority:
   - Motorcycle: MOTORCYCLE -> CAR -> BUS
   - Car: CAR -> BUS
   - Bus: BUS
3. Allocate first free compatible spot.

## Data model (in-memory)
- `ParkingLot`: floors, active tickets.
- `ParkingFloor`: spot queues and counters.
- `ParkingSpot`: type, floor, lock-protected occupancy.
- `Ticket`: vehicle, spot, entry/exit timestamps.
