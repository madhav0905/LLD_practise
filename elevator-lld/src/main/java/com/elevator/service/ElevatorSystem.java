package com.elevator.service;

import com.elevator.model.Elevator;
import com.elevator.model.ElevatorRequest;
import com.elevator.strategy.DispatchStrategy;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ElevatorSystem implements AutoCloseable {
    private final List<Elevator> elevators;
    private final Dispatcher dispatcher;
    private ScheduledExecutorService scheduler;
    private final int floorCount;

    public ElevatorSystem(int floorCount, int elevatorCount, DispatchStrategy strategy) {
        if (floorCount < 1 || elevatorCount < 1)
            throw new IllegalArgumentException("Building and elevator counts must be positive");
        this.floorCount = floorCount;
        elevators = java.util.stream.IntStream.range(0, elevatorCount).mapToObj(i -> new Elevator(i + 1, floorCount - 1, 0)).toList();
        dispatcher = new Dispatcher(elevators, strategy);
    }

    public void requestElevator(ElevatorRequest request) {
        if (request.sourceFloor() < 0 || request.sourceFloor() >= getFloorCount())
            throw new IllegalArgumentException("Invalid source floor");
        dispatcher.dispatch(request);
    }

    public void requestDestination(int elevatorId, int destinationFloor) {
        getElevator(elevatorId).addStop(destinationFloor);
    }

    public void tick() {
        elevators.forEach(Elevator::tick);
        printStatus();
    }

    public void start(long tickMillis) {
        if (scheduler != null) throw new IllegalStateException("System already started");
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::tick, 0, tickMillis, TimeUnit.MILLISECONDS);
    }

    public void startMaintenance(int elevatorId) {
        getElevator(elevatorId).startMaintenance();
    }

    public void endMaintenance(int elevatorId) {
        getElevator(elevatorId).endMaintenance();
    }

    public int getFloorCount() {
        return floorCount;
    }

    private Elevator getElevator(int id) {
        return elevators.stream().filter(e -> e.snapshot().id() == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown elevator: " + id));
    }

    public void printStatus() {
        elevators.forEach(e -> System.out.println(e.snapshot()));
    }

    @Override
    public void close() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) scheduler.shutdownNow();
            } catch (InterruptedException ex) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
