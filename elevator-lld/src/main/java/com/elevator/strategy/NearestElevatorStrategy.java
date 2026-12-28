package com.elevator.strategy;

import com.elevator.model.Elevator;

import java.util.Comparator;
import java.util.List;

public class NearestElevatorStrategy implements DispatchStrategy {
    @Override
    public Elevator selectElevator(List<Elevator> elevators, int sourceFloor) {
        return elevators.stream().filter(Elevator::isAvailable)
                .min(Comparator.comparingInt(e -> e.distanceFrom(sourceFloor)))
                .orElseThrow(() -> new IllegalStateException("No elevator is currently available"));
    }
}
