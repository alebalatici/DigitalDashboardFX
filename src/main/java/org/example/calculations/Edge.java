package org.example.calculations;

import org.example.core.*;
import org.example.session.AppSessionNavigation;
import org.example.session.AppSessionTelemetryPreferences;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class Edge {
    private final PointOfInterest source;
    private final PointOfInterest destination;
    private final double distanceKm;
    private final double trafficFactor;
    //Random, but fixed for the edge: the speed itself follows the speed preference without rebuilding the graph
    private final double speedPosition;

    public Edge(PointOfInterest source, PointOfInterest destination) {
        this.source = source;
        this.destination = destination;
        this.distanceKm = CalculationsService.HavesineDistance(source, destination);
        this.trafficFactor = CalculationsService.generateTrafficFactor();
        this.speedPosition = CalculationsService.generateSpeedPosition();
    }

    public PointOfInterest getSource() {
        return source;
    }

    public PointOfInterest getDestination() {
        return destination;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getSpeedKmh() {
        return getSpeedKmh(1);
    }

    public double getSpeedKmhArrivalTime(LocalDateTime arrivalTime) {
        if (source instanceof City) {
            double cityTrafficFactor = CalculationsService.getCityCongestionFactor((City) source, arrivalTime);
            return getSpeedKmh(cityTrafficFactor);
        }
        if (destination instanceof City) {
            double cityTrafficFactor = CalculationsService.getCityCongestionFactor((City) destination, arrivalTime);
            return getSpeedKmh(cityTrafficFactor);
        }

        return getSpeedKmh();
    }

    public double getTrafficFactorArrivalTime(LocalDateTime arrivalTime) {
        if (source instanceof City) {
            double cityTrafficFactor = CalculationsService.getCityCongestionFactor((City) source, arrivalTime);
            return trafficFactor * cityTrafficFactor;
        }

        if (destination instanceof City) {
            double cityTrafficFactor = CalculationsService.getCityCongestionFactor((City) destination, arrivalTime);
            return trafficFactor * cityTrafficFactor;
        }

        return trafficFactor;
    }

    public double getFuelConsumptionArrivalTime(LocalDateTime arrivalTime, Vehicle vehicle) {
        if (source instanceof City) {
            double cityTrafficFactor = CalculationsService.getCityCongestionFactor((City) source, arrivalTime);
            return getFuelConsumption(vehicle, cityTrafficFactor);
        }

        if (destination instanceof City) {
            double cityTrafficFactor = CalculationsService.getCityCongestionFactor((City) destination, arrivalTime);
            return getFuelConsumption(vehicle, cityTrafficFactor);
        }

        return getFuelConsumption(vehicle);
    }

    /**
     * The speed allowed by the traffic, but never above the speed limit from the settings
     */
    public double getSpeedKmh(double cityTrafficFactor) {
        double defaultSpeed = CalculationsService.getDefaultSpeed(this.speedPosition);
        double trafficSpeed = CalculationsService.SpeedKmh(source, destination, this.trafficFactor, defaultSpeed) / cityTrafficFactor;
        return Math.min(trafficSpeed, AppSessionNavigation.getInstance().getMaxSpeedLimit());
    }

    public double getDrivingTime() {
        return getDrivingTime(1);
    }

    public double getDrivingTime(double cityTrafficFactor) {
        return distanceKm / getSpeedKmh(cityTrafficFactor);
    }

    /**
     * Returns the duration of the drive + the duration of the stop at the given location in hours
     * @return the total minutes being spent driving + stoping at a certain location in hours
     */
    public double getRoadAndStopDuration() {
        double stopMinutes = getDrivingTime() * 60;
        if (destination instanceof RestStation) {
            stopMinutes += ((RestStation) destination).getAverageStopDuration();
        }
        return stopMinutes / 60;
    }

    public double getQualityScore() {
        if (destination instanceof Hotel) {
            return (double) ((Hotel) destination).getStars() / 5;
        }
        else if (destination instanceof Restaurant) {
            return ((Restaurant) destination).getRating() / 10.0;
        }
        return 1.0;
    }

    public double getWeight(double cityTrafficFactor) {
        RoutingCriterion routingCriterion = AppSessionTelemetryPreferences.getInstance().getRoutingCriterion();
        double weight = 0;
        switch (routingCriterion) {
            case MIN_DISTANCE -> weight = distanceKm;
            case MIN_TIME -> weight = getDrivingTime(cityTrafficFactor);
            case BEST_SERVICES -> weight = 2.0 - getQualityScore();
        }
        return weight;
    }

    public double getWeight() {
        return getWeight(1);
    }

    public double getFuelConsumption(Vehicle vehicle, double cityTrafficFactor) {
        return EnergyModel.getConsumption(vehicle, distanceKm, getSpeedKmh(cityTrafficFactor), this.trafficFactor * cityTrafficFactor);
    }

    public double getFuelConsumption(Vehicle vehicle) {
        return getFuelConsumption(vehicle, 1);
    }
}