package org.example.algorithms;

import org.example.calculations.CalculationsService;
import org.example.calculations.Edge;
import org.example.calculations.RoutingCriterion;
import org.example.calculations.ServiceException;
import org.example.core.*;
import org.example.session.AppSessionTelemetryPreferences;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class Dijkstra {
    public static JourneyState applyNodeRefuelAndRestRules(JourneyState currentState, Vehicle vehicle) {
        PointOfInterest current = currentState.node;
        double fuel = currentState.fuelLiters;
        double restHours = currentState.driveHoursSinceRest;
        double todayHours = currentState.driveHoursToday;

        double maxDrivingHours = AppSessionTelemetryPreferences.getInstance().getMaxDriveHoursBeforeRest();
        double maxHoursBeforeHotel = AppSessionTelemetryPreferences.getInstance().getMaxDriveHoursBeforeHotel();

        double differenceRest = maxDrivingHours - restHours - 1;
        double differenceHotel = maxHoursBeforeHotel - todayHours - 1;

        double minutesStopped = 0.0;

        if (current instanceof GasStation) {
            double minFuelThreshold = vehicle.getUsableCapacity() * 0.30;
            boolean isElectric = vehicle.getEngineType() == Vehicle.EngineType.ELECTRIC;

            if (differenceRest <= 0) {
                restHours = 0.0;
                minutesStopped = ((GasStation) current).getAverageStopDuration();
            }

            if (currentState.fuelLiters <= minFuelThreshold) {
                if (canRefuel((GasStation) current, vehicle)) {
                    minutesStopped = ((GasStation) current).getAverageStopDuration();

                    if (isElectric) {
                        minutesStopped += CalculationsService.getTotalMinutesForCharging(fuel, (GasStation) current, vehicle);
                    }
                    fuel = vehicle.getUsableCapacity();
                }
            }
        }

        else if (current instanceof Restaurant && differenceRest <= 0) {
            restHours = 0.0;
            minutesStopped = ((Restaurant) current).getAverageStopDuration();
        }

        else if (current instanceof Hotel && differenceHotel <= 0) {
            restHours = 0.0;
            todayHours = 0.0;
            minutesStopped = ((Hotel) current).getAverageStopDuration();
        }

        return new JourneyState(current, currentState.cost, restHours, todayHours, fuel, minutesStopped);
    }

    private static boolean canRefuel(GasStation gasStation, Vehicle vehicle) {
        return vehicle.getEngineType() != Vehicle.EngineType.ELECTRIC || (gasStation.hasElectricCharger() && gasStation.getChargingPowerKw() > 0);
    }

    public static boolean isValidEdgeTransition(JourneyState currentState, PointOfInterest neighbour, PointOfInterest destination, double driveDurationHours, double fuelNeeded) {
        boolean reachesDestination = neighbour.equals(destination);
        double fuelAfterDrive = currentState.fuelLiters - fuelNeeded;

        if (fuelAfterDrive < 0) {
            return false;
        }

        /*
        if (fuelAfterDrive <= 15 && !(neighbour instanceof GasStation) && !reachesDestination) {
            return false;
        }*/

        double maxHoursBeforeHotel = AppSessionTelemetryPreferences.getInstance().getMaxDriveHoursBeforeHotel();
        boolean reachesHotel = neighbour instanceof Hotel;
        double totalHoursToday = currentState.driveHoursToday + driveDurationHours;

        if (maxHoursBeforeHotel - totalHoursToday < 0 && !reachesHotel && !reachesDestination) {
            return false;
        }

        return true;
    }

    static boolean validNeighbours(PointOfInterest current, PointOfInterest neighbour) {
        if (current instanceof City && !(neighbour instanceof VirtualPoint)) return false;
        if (neighbour instanceof City && !(current instanceof VirtualPoint)) return false;
        return true;
    }

    private static PathResult reconstructPath(JourneyState destinationState) {
        List<Edge> path = new ArrayList<>();
        Map<PointOfInterest, LocalDateTime> arrivalTimes = new HashMap<>();
        Map<PointOfInterest, Double> departureFuel = new HashMap<>();
        double totalKm = 0.0;

        JourneyState state = destinationState;
        while (state.previous != null) {
            path.add(state.edge);
            totalKm += state.edge.getDistanceKm();
            arrivalTimes.put(state.node, state.arrivalTime);
            departureFuel.put(state.node, state.departureFuel);
            state = state.previous;
        }
        arrivalTimes.put(state.node, state.arrivalTime);
        departureFuel.put(state.node, state.departureFuel);

        Collections.reverse(path);
        double totalHours = Duration.between(state.arrivalTime, destinationState.arrivalTime).toSeconds() / 3600.0;
        return new PathResult(path, destinationState.cost, totalHours, totalKm, arrivalTimes, departureFuel);
    }

    /**
     * A location can be reached cheaper but with less fuel or with more hours driven, so the cheapest state alone is not enough.
     * States are extracted in ascending order of cost, so an explored state that has at least as much fuel
     * and at most as many hours driven makes the new one useless.
     */
    private static boolean isDominated(JourneyState state, List<JourneyState> exploredStates) {
        for (JourneyState explored : exploredStates) {
            if (explored.fuelLiters >= state.fuelLiters && explored.driveHoursToday <= state.driveHoursToday) {
                return true;
            }
        }
        return false;
    }

    private static boolean wasVisited(JourneyState state, PointOfInterest pointOfInterest) {
        for (JourneyState current = state; current != null; current = current.previous) {
            if (current.node.equals(pointOfInterest)) {
                return true;
            }
        }
        return false;
    }

    public static double penalizeEdgeWeight(Vehicle vehicle, JourneyState currentState, PointOfInterest neighbour, PointOfInterest destination) {
        double fuelRatio = currentState.fuelLiters / vehicle.getUsableCapacity();
        double totalPenalization = 0.0;

        if (fuelRatio < 0.30 && !neighbour.equals(destination)) {
            if (!(neighbour instanceof GasStation)) {
                totalPenalization += 5000.0 * (0.30 - fuelRatio);
            }

            else if (!canRefuel((GasStation) neighbour, vehicle)) {
                totalPenalization += 5000.0 * (0.30 - fuelRatio);
            }
        }

        double maxHoursSinceRest = AppSessionTelemetryPreferences.getInstance().getMaxDriveHoursBeforeRest();
        double hoursSinceRest = currentState.driveHoursSinceRest;
        double hoursSinceRestRatio = hoursSinceRest / maxHoursSinceRest;

        if (hoursSinceRestRatio > 0.80 && !(neighbour instanceof Restaurant) && !(neighbour instanceof GasStation) && !(neighbour.equals(destination))) {
            totalPenalization += 500.0 * (hoursSinceRestRatio - 0.70);
        }

        double maxHoursSinceHotel = AppSessionTelemetryPreferences.getInstance().getMaxDriveHoursBeforeHotel();
        double hoursSinceHotel = currentState.driveHoursToday;
        double hoursSinceHotelRatio = hoursSinceHotel / maxHoursSinceHotel;
        if (hoursSinceHotelRatio > 0.80 && !(neighbour instanceof Hotel) && !(neighbour.equals(destination))) {
            totalPenalization += 500.0 * (hoursSinceHotelRatio - 0.70);
        }

        return totalPenalization;
    }

    public static PathResult dijkstra(
            Map<PointOfInterest, List<Edge>> adjacencyList,
            PointOfInterest start,
            PointOfInterest destination,
            LocalDateTime startDateTime,
            Vehicle vehicle) {

        if (adjacencyList == null || start == null || destination == null || startDateTime == null || vehicle == null) {
            throw new ServiceException("Null arguments provided to Dijkstra algorithm");
        }

        //The states already explored for each location (Point of Interest)
        Map<PointOfInterest, List<JourneyState>> exploredStates = new HashMap<>();

        PriorityQueue<JourneyState> priorityQueue = new PriorityQueue<>();

        JourneyState startState = new JourneyState(start, 0.0, 0.0, 0.0, vehicle.getUsableFuel());
        startState.arrivalTime = startDateTime;
        startState.departureFuel = startState.fuelLiters;
        priorityQueue.add(startState);

        while (!priorityQueue.isEmpty()) {
            JourneyState currentState = priorityQueue.poll();
            PointOfInterest current = currentState.node;

            if (current.equals(destination)) {
                return reconstructPath(currentState);
            }

            List<JourneyState> currentExplored = exploredStates.computeIfAbsent(current, k -> new ArrayList<>());
            if (isDominated(currentState, currentExplored)) {
                continue;
            }
            currentExplored.add(currentState);

            JourneyState updatedState = applyNodeRefuelAndRestRules(currentState, vehicle);
            currentState.departureFuel = updatedState.fuelLiters;
            LocalDateTime departureTime = currentState.arrivalTime.plusSeconds(Math.round(updatedState.minutesStopped * 60));
            List<Edge> neighbours = adjacencyList.getOrDefault(current, Collections.emptyList());

            for (Edge edge : neighbours) {
                PointOfInterest neighbour = edge.getDestination();

                if (!validNeighbours(updatedState.node, neighbour)) continue;


                double driveDurationHours;
                double fuelNeeded;
                double edgeWeight;
                if (current instanceof City || neighbour instanceof City) {
                    double trafficFactor;
                    if (current instanceof City) {
                        trafficFactor = CalculationsService.getCityCongestionFactor((City) current, departureTime);
                    }

                    else {
                        trafficFactor = CalculationsService.getCityCongestionFactor((City) neighbour, departureTime);
                    }
                    driveDurationHours = edge.getDrivingTime(trafficFactor);
                    fuelNeeded = edge.getFuelConsumption(vehicle, trafficFactor);
                    edgeWeight = edge.getWeight(trafficFactor);
                }

                else {
                    driveDurationHours = edge.getDrivingTime();
                    fuelNeeded = edge.getFuelConsumption(vehicle);
                    edgeWeight = edge.getWeight();
                }

                //The stop at the current location is part of the total time, so it counts in the cost of leaving it
                if (AppSessionTelemetryPreferences.getInstance().getRoutingCriterion() == RoutingCriterion.MIN_TIME) {
                    edgeWeight += updatedState.minutesStopped / 60;
                }

                edgeWeight += penalizeEdgeWeight(vehicle, updatedState, neighbour, destination);

                if (!isValidEdgeTransition(updatedState, neighbour, destination, driveDurationHours, fuelNeeded)) {
                    continue;
                }

                if (wasVisited(currentState, neighbour)) {
                    continue;
                }

                JourneyState nextState = new JourneyState(neighbour, currentState.cost + edgeWeight, updatedState.driveHoursSinceRest + driveDurationHours, updatedState.driveHoursToday + driveDurationHours, updatedState.fuelLiters - fuelNeeded);
                if (isDominated(nextState, exploredStates.getOrDefault(neighbour, Collections.emptyList()))) {
                    continue;
                }

                nextState.previous = currentState;
                nextState.edge = edge;
                nextState.arrivalTime = departureTime.plusSeconds(Math.round(driveDurationHours * 3600));
                nextState.departureFuel = nextState.fuelLiters;
                priorityQueue.add(nextState);
            }
        }

        return null;
    }
}