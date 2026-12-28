package com.elevator.state;

import com.elevator.enums.Direction;
import com.elevator.model.Elevator;

public class MovingState implements ElevatorState {
    @Override
    public void tick(Elevator elevator) {
        Integer next = elevator.nextStopInternal();
        if (next == null) {
            elevator.setDirectionInternal(Direction.IDLE);
            elevator.setStateInternal(new IdleState());
            return;
        }
        int current = elevator.getCurrentFloorInternal();
        if (next == current) {
            elevator.removeStopInternal(current);
            elevator.openDoorInternal();
            elevator.setStateInternal(new DoorOpenState());
            return;
        }
        Direction direction = next > current ? Direction.UP : Direction.DOWN;
        elevator.setDirectionInternal(direction);
        elevator.setCurrentFloorInternal(current + (direction == Direction.UP ? 1 : -1));
        if (elevator.getCurrentFloorInternal() == next) {
            elevator.removeStopInternal(next);
            elevator.openDoorInternal();
            elevator.setStateInternal(new DoorOpenState());
        }
    }

    @Override
    public void acceptRequest(Elevator elevator, int floor) {
        elevator.addStopInternal(floor);
    }

    @Override
    public String name() {
        return "MOVING";
    }
}
