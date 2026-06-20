# 🚗 Ride-Sharing System (Console-Based Java)

A backend-style simulation of a ride-sharing platform (Uber/Lyft-like), built with
clean OOP design, the **Strategy pattern** for fare calculation, custom exceptions,
and a proper layered architecture.

## How to Run

Requires JDK 8+.

```bash
cd src
javac -d ../bin $(find . -name "*.java")
cd ../bin
java com.rideshare.main.Main
```

Or, from the project root:

```bash
find src -name "*.java" > sources.txt
javac -d bin @sources.txt
java -cp bin com.rideshare.main.Main
```

## Package Structure

```
com.rideshare
│
├── models        -> User, Rider, Driver, Vehicle, Ride
├── services      -> RiderService, DriverService, MatchingService, RideService
├── strategies    -> FareStrategy (interface), NormalFare, SurgeFare
├── enums         -> RideStatus, VehicleType
├── exceptions    -> NoDriverAvailableException, InvalidRideException,
│                    InvalidRideStateException, DriverUnavailableException,
│                    UserNotFoundException
├── utils         -> IdGenerator, EtaCalculator
└── main          -> Main (console entry point)
```

## Design Highlights

- **Strategy Pattern**: `FareStrategy` interface with `NormalFare` and `SurgeFare`
  implementations. `RideService` dynamically picks a strategy based on real-time
  driver supply vs. ride-request demand — no `if/else` fare logic scattered around.
- **Separation of concerns**: Models hold only state. All business logic
  (matching, fare calculation, lifecycle transitions) lives in services.
- **Enums over strings**: `RideStatus` and `VehicleType` are enums, not magic strings.
- **Custom exceptions** for every real-world edge case instead of generic
  `RuntimeException` or silent failures.
- **Ride lifecycle** strictly enforced via state checks in `RideService`:
  `REQUESTED -> ACCEPTED -> ONGOING -> COMPLETED` (or `CANCELLED` at any
  non-terminal point).

## Features Implemented

✅ Rider & driver registration
✅ Nearest-available-driver matching (`MatchingService`)
✅ Dynamic fare calculation via Strategy pattern
✅ Ride lifecycle: request → accept → start → end
✅ Ride history per rider
✅ **Surge pricing** — auto-triggered when active demand significantly
   exceeds available driver supply
✅ **Rating system** — riders rate drivers after a completed ride; driver's
   average rating is tracked and displayed
✅ **Cancellation logic** — either party can cancel; mid-ride cancellations
   apply a penalty fare and increment a cancellation counter
✅ **Multiple vehicle types** — MINI / SEDAN / SUV, each with its own fare
   multiplier; matching prefers exact vehicle-type match, falls back to any
   available driver
✅ **ETA calculation** — based on distance between driver and rider, using a
   simulated average speed

## Edge Cases Handled

- No driver available at all → `NoDriverAvailableException`
- Invalid / unknown ride ID → `InvalidRideException`
- Starting/ending/cancelling a ride in the wrong state (e.g. ending a ride
  that hasn't started) → `InvalidRideStateException`
- Unknown rider/driver ID lookups → `UserNotFoundException`
- Rating a ride that isn't completed yet → rejected with a clear message

## Sample Console Flow

```
1. Register Rider
2. Register Driver
3. Request Ride
4. Start Ride
5. End Ride
6. View Ride History
7. Cancel Ride
8. Rate Driver
9. View All Drivers
10. View All Rides
0. Exit
```

## Notes on Scaling (for interview discussion)

- Locations are simulated as integers on a 1D line (`Math.abs(a - b)`) to keep
  the demo simple — in a real system this would be lat/long with a geospatial
  index (e.g. Uber's H3, a quadtree, or Redis geo-sets) for fast nearest-driver
  queries instead of an O(n) scan.
- `RideService` currently holds in-memory state in a `LinkedHashMap`; this would
  be swapped for a persistent store (Postgres for transactional ride/user data,
  Redis for live driver location/availability) in production.
- Surge detection here is a simple demand/supply ratio over in-flight requests;
  a real system would compute this per geo-zone over a sliding time window.
- The Strategy pattern for fares makes it trivial to add new pricing models
  (e.g. `PromoFare`, `NightFare`) without touching `RideService`'s core logic.
