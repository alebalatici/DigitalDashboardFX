package org.example.algorithms;

import org.example.calculations.Edge;
import org.example.core.PointOfInterest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PathResult {
    private final List<Edge> path;

    private final double totalCost;

    private final double totalHours;
    private final double totalKm;

    private final Map<PointOfInterest, LocalDateTime> arrivalTimes;
    private final Map<PointOfInterest, Double> departureFuel;

    public PathResult(List<Edge> path, double totalCost, double totalHours, double totalKm, Map<PointOfInterest, LocalDateTime> arrivalTimes, Map<PointOfInterest, Double> departureFuel) {
        this.path = path;
        this.totalCost = totalCost;
        this.totalHours = totalHours;
        this.totalKm = totalKm;
        this.arrivalTimes = arrivalTimes;
        this.departureFuel = departureFuel;
    }

    public List<Edge> getPath() {
        return path;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public double getTotalKm() {
        return totalKm;
    }

    public Map<PointOfInterest, LocalDateTime> getArrivalTimes() {
        return arrivalTimes;
    }

    /**
     * The fuel level when leaving each location, after a possible refuel (for the destination: the fuel left on arrival)
     */
    public Map<PointOfInterest, Double> getDepartureFuel() {
        return departureFuel;
    }

    public List<PointOfInterest> getPointsOfInterest() {
        List<PointOfInterest> points = new ArrayList<>();
        if (!path.isEmpty()) {
            points.add(path.get(0).getSource());
            for (Edge edge : path) {
                points.add(edge.getDestination());
            }
        }
        return points;
    }
}