package com.elevator.service;

import com.elevator.model.Elevator;
import com.elevator.model.ElevatorRequest;
import com.elevator.strategy.DispatchStrategy;

import java.util.List;

public class Dispatcher {
    private final List<Elevator> elevators;
    private final DispatchStrategy strategy;

    public Dispatcher(List<Elevator> elevators, DispatchStrategy strategy) {
        this.elevators = elevators;
        this.strategy = strategy;
    }

    public void dispatch(ElevatorRequest request) {
        Elevator elevator = strategy.selectElevator(elevators, request.sourceFloor());
        elevator.addStop(request.sourceFloor());
        System.out.printf("Assigned floor %d (%s) to elevator %d%n", request.sourceFloor(), request.direction(), elevator.snapshot().id());
    }
}
