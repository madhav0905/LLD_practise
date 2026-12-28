package com.elevator.strategy;

import com.elevator.enums.Direction;

import java.util.NavigableSet;

public class LookSchedulingStrategy implements SchedulingStrategy {
    @Override
    public Integer nextStop(int currentFloor, Direction direction, NavigableSet<Integer> stops) {
        if (stops.isEmpty()) return null;
        if (direction == Direction.UP) {
            Integer higher = stops.higher(currentFloor);
            return higher != null ? higher : stops.lower(currentFloor);
        }
        if (direction == Direction.DOWN) {
            Integer lower = stops.lower(currentFloor);
            return lower != null ? lower : stops.higher(currentFloor);
        }
        Integer higherOrSame = stops.ceiling(currentFloor);
        return higherOrSame != null ? higherOrSame : stops.lower(currentFloor);
    }

    @Override
    public String getName() {
        return "LOOK";
    }
}
