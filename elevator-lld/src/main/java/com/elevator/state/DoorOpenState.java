package com.elevator.state;

import com.elevator.enums.Direction;
import com.elevator.model.Elevator;

public class DoorOpenState implements ElevatorState {
    private int ticksRemaining = 2;

    @Override
    public void tick(Elevator elevator) {
        if (--ticksRemaining > 0) return;
        elevator.closeDoorInternal();
        if (elevator.hasStopsInternal()) elevator.setStateInternal(new MovingState());
        else {
            elevator.setDirectionInternal(Direction.IDLE);
            elevator.setStateInternal(new IdleState());
        }
    }

    @Override
    public void acceptRequest(Elevator elevator, int floor) {
        elevator.addStopInternal(floor);
    }

    @Override
    public String name() {
        return "DOOR_OPEN";
    }
}
