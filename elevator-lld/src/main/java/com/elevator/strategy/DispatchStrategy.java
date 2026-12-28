package com.elevator.strategy;

import com.elevator.model.Elevator;

import java.util.List;

public interface DispatchStrategy {
    Elevator selectElevator(List<Elevator> elevators, int sourceFloor);
}
