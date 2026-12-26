# Parking Lot LLD — Java 18

In-memory machine-coding project covering multiple floors and gates, vehicle/spot compatibility, nearest-first allocation, per-spot locks in a ConcurrentHashMap, tickets, hourly/weekly pricing strategies, payment abstraction, and availability lookup.

Run tests with `mvn test`.

Assumptions: Bike can use any spot; Car can use Car or Truck; Truck can use Truck. One vehicle per spot. Nearest is Manhattan distance from entry gate coordinates. Billing rounds up to the next started hour/week, with a minimum of one billing unit. Payment is simulated. This is an in-memory single-JVM exercise, not distributed locking or durable transactional processing.
