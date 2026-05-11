package org.example.models;

import java.util.List;

public class Lift {
    private Integer id;
    private String name;
    private LiftState liftState;
    private LiftDirection liftDirection;
    private Floor currentFloor;
    private List<Floor> destinations;

    public Lift(Integer id, String name, LiftState liftState, LiftDirection liftDirection, Floor currentFloor, List<Floor> destinations) {
        this.id = id;
        this.name = name;
        this.liftState = liftState;
        this.liftDirection = liftDirection;
        this.currentFloor = currentFloor;
        this.destinations = destinations;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LiftState getLiftState() {
        return liftState;
    }

    public LiftDirection getLiftDirection() {
        return liftDirection;
    }

    public Floor getCurrentFloor() {
        return currentFloor;
    }

    public List<Floor> getDestinations() {
        return destinations;
    }

    public List<Floor> addDestination(Floor dst) {
        destinations.add(dst);
        return destinations;
    }

    public void setLiftState(LiftState liftState) {
        this.liftState = liftState;
    }

    public void setLiftDirection(LiftDirection liftDirection) {
        this.liftDirection = liftDirection;
    }

    public void setCurrentFloor(Floor currentFloor) {
        this.currentFloor = currentFloor;
    }

    @Override
    public String toString() {
        return "Lift{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", liftState=" + liftState +
                ", liftDirection=" + liftDirection +
                ", currentFloor=" + currentFloor +
                ", destinations=" + destinations +
                '}';
    }
}
