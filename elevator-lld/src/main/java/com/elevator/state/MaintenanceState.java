package com.elevator.state;

import com.elevator.model.Elevator;

public class MaintenanceState implements ElevatorState {
    @Override
    public void tick(Elevator elevator) {
    }

    @Override
    public void acceptRequest(Elevator elevator, int floor) {
        throw new IllegalStateException("Elevator is under maintenance");
    }

    @Override
    public String name() {
        return "MAINTENANCE";
    }
}
