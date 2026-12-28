package com.elevator.state;

import com.elevator.model.Elevator;

public class IdleState implements ElevatorState {
    @Override
    public void tick(Elevator elevator) { /* Nothing to do while idle. */ }

    @Override
    public void acceptRequest(Elevator elevator, int floor) {
        elevator.addStopInternal(floor);
        if (floor == elevator.getCurrentFloorInternal()) {
            elevator.openDoorInternal();
            elevator.setStateInternal(new DoorOpenState());
        } else {
            elevator.setStateInternal(new MovingState());
        }
    }

    @Override
    public String name() {
        return "IDLE";
    }
}
