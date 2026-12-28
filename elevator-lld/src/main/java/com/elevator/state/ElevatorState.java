package com.elevator.state;

import com.elevator.model.Elevator;

public interface ElevatorState {
    void tick(Elevator elevator);

    void acceptRequest(Elevator elevator, int floor);

    String name();
}
