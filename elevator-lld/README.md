# Elevator LLD (Java 17)

A small, runnable learning project demonstrating an elevator system with:
- **State pattern:** `IdleState`, `MovingState`, `DoorOpenState`, `MaintenanceState`.
- **Strategy pattern:** `DispatchStrategy` chooses a car; `SchedulingStrategy` names the LOOK scheduling policy.
- **LOOK scheduling:** the elevator serves pending stops in its current direction, then reverses at the last pending stop instead of travelling to the building boundary.
- **Concurrency:** one `ReentrantLock` per elevator protects its mutable state. A `ScheduledExecutorService` drives periodic ticks.

## Open in IntelliJ
1. Extract the ZIP.
2. IntelliJ → **File → Open** → select the extracted `elevator-lld` folder (the folder containing `pom.xml`).
3. Set the Project SDK to Java 17 or newer; let IntelliJ import the Maven project.
4. Run `com.elevator.Main`.

## Understand the flow
1. `Main` creates and starts `ElevatorSystem`.
2. `requestElevator()` sends a hall request to `Dispatcher`.
3. `NearestElevatorStrategy` chooses an available elevator.
4. `Elevator.addStop()` delegates the request to its current state.
5. `IdleState` changes the elevator to `MovingState` when a stop is added.
6. Every scheduler tick calls `Elevator.tick()`, which delegates to the current state. `MovingState` advances by one floor per tick.
7. On arrival, `DoorOpenState` keeps the door open for two ticks, then resumes movement or becomes idle.
8. A cabin request uses `requestDestination(elevatorId, floor)` and adds a stop directly to that elevator.

## Notes / deliberate simplifications
- The hall request's UP/DOWN direction is retained in `ElevatorRequest` for the API, but the basic nearest-car dispatcher currently chooses by distance only; it does not yet use direction-aware dispatching.
- The LOOK stop queue is held inside each `Elevator` as a `TreeSet`. Requests opposite to the current sweep are served after the elevator reverses.
- `SchedulingStrategy` is included to make the strategy role visible; the LOOK next-stop calculation currently lives in `Elevator.nextStopInternal()` so it can safely inspect the elevator's locked state. A next refactor could move the decision behind a strategy method that accepts an immutable snapshot.
- This is an interview-practice simulation, not production lift-control software. Capacity, door obstruction sensors, safety interlocks, fire mode, and robust dispatch reservation are omitted.
- `tick()` can also be called manually if you want deterministic step-by-step debugging; comment out `start()` in `Main` and call `system.tick()` yourself.
