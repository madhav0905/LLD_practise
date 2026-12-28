package com.elevator.model;

import com.elevator.enums.Direction;

public record ElevatorRequest(int sourceFloor, Direction direction) {
}
