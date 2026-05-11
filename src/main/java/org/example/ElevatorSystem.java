package org.example;

import org.example.models.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ElevatorSystem {

    private List<Floor> floorList;
    private List<Lift> liftList;
    private Map<Integer, Floor> floorMap;

    public ElevatorSystem(Integer floors, Integer lifts) {
        this.floorList = new ArrayList<>();
        this.liftList = new ArrayList<>();
        this.floorMap = new HashMap<>();

        for (int floor = 0; floor < floors; floor++) {
            this.floorList.add(new Floor(floor, Integer.toString(floor)));
            this.floorMap.put(floor, this.floorList.getLast());
        }

        for (int lift = 0; lift < lifts; lift++) {
            liftList.add(new Lift(lift, Integer.toString(lift), LiftState.IDLE, LiftDirection.IDLE, this.floorList.getFirst(), new ArrayList<>()));
        }


        Thread t = new Thread(this::simulateLiftMovement);
        t.setDaemon(true);
        t.start();

    }

    public void simulateLiftMovement() {
        while (true) {
            System.out.println("[LOG] Running Lift Movement Simulation");

            // Simulates lifts movement.
            this.liftList.forEach(lift -> {

                // If in IDLE & destination is empty just return
                if (lift.getLiftState() == LiftState.IDLE && lift.getDestinations().isEmpty()) {
                    System.out.printf("[LOG] Lift %s idle \n", lift.getId());
                    return;
                }

                // If not in idle already , put it in idle state & return.
                if (lift.getDestinations().isEmpty()) {
                    System.out.printf("[LOG] Lift %s has no destinations , idle \n", lift.getId());
                    lift.setLiftState(LiftState.IDLE);
                    lift.setLiftDirection(LiftDirection.IDLE);
                    return;
                }

                // If destination is not empty
                // Then calculate the direction & update it
                LiftDirection liftDirection = this.calculateLiftDirection(lift.getCurrentFloor(),
                        lift.getDestinations().getFirst());

                lift.setLiftDirection(liftDirection);

                // Inc / Dec the current based on dir & if the new cur floor == dest.firt & the pop it
                if (liftDirection == LiftDirection.UP) {
                    lift.setCurrentFloor(this.floorMap.get(lift.getCurrentFloor().getId() + 1));
                    System.out.printf("[LOG] Lift %s is going UP ", lift.getId());
                } else if (liftDirection == LiftDirection.DOWN) {
                    lift.setCurrentFloor(this.floorMap.get(lift.getCurrentFloor().getId() - 1));
                    System.out.printf("[LOG] Lift %s is going DOWN ", lift.getId());
                }
                lift.setLiftState(LiftState.IN_TRANSIT);
                System.out.printf(" & currently at floor %s ", lift.getCurrentFloor().getId());
                if (lift.getCurrentFloor().equals(lift.getDestinations().getFirst())) {
                    System.out.printf(" & reached its destination %s ", lift.getDestinations().getFirst().getId());
                    lift.getDestinations().removeFirst();
                }

                System.out.println("");
            });

            try {
                Thread.sleep(Duration.ofSeconds(1));
            } catch (InterruptedException e) {
                System.out.printf("[ERROR] InterruptedException occured during sleep : %s", e);
                break;
            }
        }
    }

    private LiftDirection calculateLiftDirection(Floor from, Floor to) {
        return (from.getId() - to.getId()) > 0 ? LiftDirection.DOWN : LiftDirection.UP;
    }

    public ElevatorSystem(List<Floor> floorList, List<Lift> liftList) {
        this.floorList = floorList;
        this.liftList = liftList;
    }

    public Lift requestLift(Floor from, Floor to) {
        // Calculate the direction user is willing to go.
        UserDirection userDirection = (from.getId() - to.getId()) > 0 ? UserDirection.DOWN : UserDirection.UP;

        // Approach 0 :
        // If all lifts are in IDLE state , then assign a random lift.
        List<Lift> liftsInIdleState = this.getLiftsInState(LiftState.IDLE);
        if (!liftsInIdleState.isEmpty() && liftsInIdleState.size() == this.liftList.size()) {
            // all lifts are in IDLE state

            Lift assignedLift = liftsInIdleState.getFirst();
            assignedLift.addDestination(to);
            assignedLift.setLiftState(LiftState.WAIT_TRANSIT);
            return assignedLift;
        }


        // Approach 1 :
        // Filter the lifts which are moving in that direction.
        List<Lift> liftsMovingInDir = this.getLiftsInDirection(this.mapUserDirectionToLiftDirection(userDirection));
        // Filter the lifts which are less than if up or greater than if down.
        if (this.mapUserDirectionToLiftDirection(userDirection) == LiftDirection.UP) {
            // Filter lifts which are less than current user floor
            List<Lift> liftsLesserThanOrEqualFloor = this.getLiftsLesserThanOrEqualFloor(from);

            // Check if any of the `liftsLesserThanOrEqualFloor` have `to` as their destination.
            Lift existingDestinationLift = findDestinationAlreadyExists(to, liftsLesserThanOrEqualFloor);
            if (existingDestinationLift != null) return existingDestinationLift;


            Lift nearestLift = liftsLesserThanOrEqualFloor.stream().min((Lift a, Lift b) ->
                    (a.getCurrentFloor().getId()) - (b.getCurrentFloor().getId())).orElse(null);


            // The find the nearest & assign.
            if (nearestLift != null) {
                nearestLift.addDestination(to);
                if (nearestLift.getLiftState().equals(LiftState.IDLE))
                    nearestLift.setLiftState(LiftState.WAIT_TRANSIT);
                return nearestLift;
            }

            // Else we need to return a random lift.

        } else if (this.mapUserDirectionToLiftDirection(userDirection) == LiftDirection.DOWN) {
            // Filter lifts which are greater than current user floor
            List<Lift> liftsGraterThanOrEqualFloor = this.getLiftsGraterThanOrEqualFloor(from);

            Lift existingDestinationLift = findDestinationAlreadyExists(to, liftsGraterThanOrEqualFloor);
            if (existingDestinationLift != null) return existingDestinationLift;

            // The find the nearest & assign.
            Lift nearestLift = liftsGraterThanOrEqualFloor.stream().min((Lift a, Lift b) ->
                    (a.getCurrentFloor().getId()) - (b.getCurrentFloor().getId())).orElse(null);


            // The find the nearest & assign.
            if (nearestLift != null) {
                nearestLift.addDestination(to);
                if (nearestLift.getLiftState().equals(LiftState.IDLE))
                    nearestLift.setLiftState(LiftState.WAIT_TRANSIT);
                return nearestLift;
            }

        }


        // Approach 2 :
        // Filter the lifts which are moving & opp direction of user wanted.
        // Filter the noes that are going till the nearest floor as of user from
        // Then assign it.

        // Approach 3 :
        Lift randomliftAssign = this.liftList.get(ThreadLocalRandom.current().nextInt(this.liftList.size()));
        randomliftAssign.addDestination(to);
        if (randomliftAssign.getLiftState().equals(LiftState.IDLE))
            randomliftAssign.setLiftState(LiftState.WAIT_TRANSIT);

        // Assign it to a random lift.
        return randomliftAssign;
    }

    private static Lift findDestinationAlreadyExists(Floor to, List<Lift> liftsGraterThanOrEqualFloor) {
        // Check if any of the `liftsGraterThanOrEqualFloor` have `to` as their destination.
        return liftsGraterThanOrEqualFloor.stream().filter(lift -> {
            return lift.getDestinations().contains(to);
        }).findFirst().orElse(null);
    }

    private List<Lift> getLiftsInState(LiftState state) {
        return this.liftList.stream().filter(lift -> lift.getLiftState() == state).toList();
    }

    private List<Lift> getLiftsInDirection(LiftDirection liftDirection) {
        return this.liftList.stream().filter(lift -> lift.getLiftDirection() == liftDirection).toList();
    }

    private List<Lift> getLiftsGraterThanOrEqualFloor(Floor floor) {
        return this.liftList.stream().filter(lift -> lift.getCurrentFloor().getId() >= floor.getId()).toList();
    }

    private List<Lift> getLiftsLesserThanOrEqualFloor(Floor floor) {
        return this.liftList.stream().filter(lift -> lift.getCurrentFloor().getId() <= floor.getId()).toList();
    }

    private LiftDirection mapUserDirectionToLiftDirection(UserDirection userDirection) {
        switch (userDirection) {
            case UP -> {
                return LiftDirection.UP;
            }
            case DOWN -> {
                return LiftDirection.DOWN;
            }
        }
        return LiftDirection.IDLE;
    }


}
