package com.elevator.model;

import com.elevator.enums.Direction;
import com.elevator.enums.DoorStatus;
import com.elevator.state.*;
import com.elevator.strategy.LookSchedulingStrategy;
import com.elevator.strategy.SchedulingStrategy;

import java.util.TreeSet;
import java.util.concurrent.locks.ReentrantLock;

/**
 * One elevator car. All mutable state is guarded by lock.
 */
public class Elevator {
    private final int id;
    private final int maxFloor;
    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private final Door door = new Door();
    private final TreeSet<Integer> stops = new TreeSet<>();
    private final SchedulingStrategy schedulingStrategy = new LookSchedulingStrategy();
    private ElevatorState state = new IdleState();
    private final ReentrantLock lock = new ReentrantLock();

    public Elevator(int id, int maxFloor, int initialFloor) {
        if (maxFloor < 0 || initialFloor < 0 || initialFloor > maxFloor)
            throw new IllegalArgumentException("Invalid floor configuration");
        this.id = id;
        this.maxFloor = maxFloor;
        this.currentFloor = initialFloor;
    }

    public void addStop(int floor) {
        validateFloor(floor);
        lock.lock();
        try {
            state.acceptRequest(this, floor);
        } finally {
            lock.unlock();
        }
    }

    public void tick() {
        lock.lock();
        try {
            state.tick(this);
        } finally {
            lock.unlock();
        }
    }

    public void startMaintenance() {
        lock.lock();
        try {
            stops.clear();
            door.close();
            direction = Direction.IDLE;
            state = new MaintenanceState();
        } finally {
            lock.unlock();
        }
    }

    public void endMaintenance() {
        lock.lock();
        try {
            if (state instanceof MaintenanceState) state = new IdleState();
        } finally {
            lock.unlock();
        }
    }

    public Snapshot snapshot() {
        lock.lock();
        try {
            return new Snapshot(id, currentFloor, direction, state.name(), door.getStatus(), stops.size());
        } finally {
            lock.unlock();
        }
    }

    public int distanceFrom(int floor) {
        lock.lock();
        try {
            return Math.abs(currentFloor - floor);
        } finally {
            lock.unlock();
        }
    }

    public boolean isAvailable() {
        lock.lock();
        try {
            return !(state instanceof MaintenanceState);
        } finally {
            lock.unlock();
        }
    }

    // Internal methods are called only while this elevator's lock is held.
    public void addStopInternal(int floor) {
        validateFloor(floor);
        if (floor != currentFloor || door.getStatus() == DoorStatus.CLOSED) stops.add(floor);
    }

    public Integer nextStopInternal() {
        return schedulingStrategy.nextStop(currentFloor, direction, java.util.Collections.unmodifiableNavigableSet(stops));
    }

    public void removeStopInternal(int floor) {
        stops.remove(floor);
    }

    public boolean hasStopsInternal() {
        return !stops.isEmpty();
    }

    public int getCurrentFloorInternal() {
        return currentFloor;
    }

    public void setCurrentFloorInternal(int floor) {
        currentFloor = floor;
    }

    public void setDirectionInternal(Direction direction) {
        this.direction = direction;
    }

    public void setStateInternal(ElevatorState state) {
        this.state = state;
    }

    public void openDoorInternal() {
        door.open();
    }

    public void closeDoorInternal() {
        door.close();
    }

    private void validateFloor(int floor) {
        if (floor < 0 || floor > maxFloor)
            throw new IllegalArgumentException("Floor must be between 0 and " + maxFloor);
    }

    public record Snapshot(int id, int currentFloor, Direction direction, String state, DoorStatus doorStatus,
                           int pendingStops) {
    }
}
