package org.example;

import org.example.models.Floor;
import org.example.models.Lift;

import java.time.Duration;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() throws InterruptedException {
        ElevatorSystem elevatorSystem = new ElevatorSystem(10, 4);

        Lift lift = elevatorSystem.requestLift(new Floor(0, "0"), new Floor(2, "2"));
        System.out.printf("Assigned Lift : %s \t %s\n", lift.getId(), lift.getDestinations());

        lift = elevatorSystem.requestLift(new Floor(4, "4"), new Floor(0, "2"));
        System.out.printf("Assigned Lift : %s \t %s\n", lift.getId(), lift.getDestinations());

        lift = elevatorSystem.requestLift(new Floor(2, "0"), new Floor(1, "2"));
        System.out.printf("Assigned Lift : %s \t %s\n", lift.getId(), lift.getDestinations());

        lift = elevatorSystem.requestLift(new Floor(10, "0"), new Floor(6, "2"));
        System.out.printf("Assigned Lift : %s \t %s\n", lift.getId(), lift.getDestinations());

        lift = elevatorSystem.requestLift(new Floor(1, "0"), new Floor(7, "2"));
        System.out.printf("Assigned Lift : %s \t %s\n", lift.getId(), lift.getDestinations());

        Thread.sleep(Duration.ofSeconds(10));
    }
}
