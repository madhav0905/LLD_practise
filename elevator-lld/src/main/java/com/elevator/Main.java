package com.elevator;

import com.elevator.enums.Direction;
import com.elevator.model.ElevatorRequest;
import com.elevator.service.ElevatorSystem;
import com.elevator.strategy.NearestElevatorStrategy;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        try (ElevatorSystem system = new ElevatorSystem(10, 3, new NearestElevatorStrategy())) {
            system.start(1000); // One simulation tick every second.
            system.requestElevator(new ElevatorRequest(5, Direction.UP));
            Thread.sleep(2500);
            system.requestDestination(1, 8); // Cabin button: elevator 1, destination floor 8.
            system.requestElevator(new ElevatorRequest(2, Direction.DOWN));
            Thread.sleep(15000);
        }
    }
}
