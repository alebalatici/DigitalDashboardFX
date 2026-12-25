package org.example.algorithms;

import org.example.calculations.Edge;
import org.example.core.PointOfInterest;

import java.time.LocalDateTime;

public class JourneyState implements Comparable<JourneyState> {
    public final PointOfInterest node;
    public final double cost;
    public final double driveHoursSinceRest;
    public final double driveHoursToday;
    public final double fuelLiters;
    /*public final boolean hasStopped;*/
    public final double minutesStopped;

    //The way this state was reached, null for the start
    JourneyState previous;
    Edge edge;
    LocalDateTime arrivalTime;
    double departureFuel;

    JourneyState(PointOfInterest node, double cost, double driveHoursSinceRest, double driveHoursToday, double fuelLiters, double minutesStopped) {
        this.node = node;
        this.cost = cost;
        this.driveHoursSinceRest = driveHoursSinceRest;
        this.driveHoursToday = driveHoursToday;
        this.fuelLiters = fuelLiters;
        this.minutesStopped = minutesStopped;
    }

    public JourneyState(PointOfInterest node, double cost, double driveHoursSinceRest, double driveHoursToday, double fuelLiters) {
        this(node, cost, driveHoursSinceRest, driveHoursToday, fuelLiters, 0.0);
    }

    @Override
    public int compareTo(JourneyState other) {
        return Double.compare(this.cost, other.cost);
    }
}