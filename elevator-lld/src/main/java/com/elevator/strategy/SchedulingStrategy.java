package com.elevator.strategy;

import com.elevator.enums.Direction;

import java.util.NavigableSet;

public interface SchedulingStrategy {
    Integer nextStop(int currentFloor, Direction direction, NavigableSet<Integer> pendingStops);

    String getName();
}
