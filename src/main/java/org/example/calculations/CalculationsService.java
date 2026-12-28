package org.example.calculations;
import org.example.core.*;
import org.example.session.AppSessionTelemetryPreferences;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Random;

public class CalculationsService {
    private static final Random random = new Random();

    /**
     * Calculates the Havesine Distance between 2 points of interest
     * @param p1 The first point of interest
     * @param p2 The second point of interest
     * @return The Havesine distance between the 2 points of interest
     */
    public static double HavesineDistance(PointOfInterest p1, PointOfInterest p2) {
        try {
            return Physics.HavesineDistance(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        }
        catch (Exception e) {
            throw new ServiceException(e.getMessage());
        }
    }

    /**
     * Generates a random traffic factor
     * 0.90 -> no traffic
     * 1.25 -> heavy open road trafic
     */
    public static double generateTrafficFactor() {
        return 0.90 + (1.25 - 0.90) * random.nextDouble();
    }

    /**
     * Returns a random speed from the range of the speed preference
     */
    public static double initializeDefaultSpeed() {
        return getDefaultSpeed(random.nextDouble());
    }

    public static double generateSpeedPosition() {
        return random.nextDouble();
    }

    /**
     * Returns the default speed for a journey depending on the speed preference
     * @param position The position in the range of speeds (0 - the slowest, 1 - the fastest)
     */
    public static double getDefaultSpeed(double position) {
        DistancePreference preference = AppSessionTelemetryPreferences.getInstance().getDistancePreference();
        double defaultSpeed = 0;

        switch (preference) {
            case SHORT -> {
                defaultSpeed = 60 + (90 - 60) * position;
            }
            case MEDIUM -> {
                defaultSpeed = 80 + (110 - 80) * position;
            }
            case LONG -> {
                defaultSpeed = 100 + (130 - 100) * position;
            }
            case CUSTOM -> {
                double minimumSpeed = AppSessionTelemetryPreferences.getInstance().getCustomMinSpeed();
                double maximumSpeed = AppSessionTelemetryPreferences.getInstance().getCustomMaxSpeed();
                defaultSpeed = minimumSpeed + (maximumSpeed - minimumSpeed) * position;
            }
        }
        return defaultSpeed;
    }

    /**
     * Returns the congestion factor of the city in a given day
     * @param city The city
     * @param arrivalTime The arrival time at the city
     * @return The city's congestion factor
     */
    public static double getCityCongestionFactor(City city, LocalDateTime arrivalTime) {
        DayOfWeek day = arrivalTime.getDayOfWeek();
        boolean isWeekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);

        //A missing value in the JSON files is loaded as 0, which would mean infinite speed
        if (isWeekend && city.getWeekendCongestionFactor() > 0) {
            return city.getWeekendCongestionFactor();
        }

        return city.getWeekdayCongestionFactor() > 0 ? city.getWeekdayCongestionFactor() : 1.0;
    }

    /**
     * Returns the speed in Km/h that the vehicle will have between p1 and p2
     * We assume that the vehicle's speed is uniform throughout the journey between p1 and p2
     * @param p1 The first point of interest
     * @param p2 The second point of interest
     * We have 3 correct cases: P1 City and P2 VirtualPoint, P1 VirtualPoint and P2 City and neither P1 or P2 are cities
     * @return The vehicle's speed
     * Note: Because we have Virtual Points, we have to assume that p1 and p2 can't both be cities
     */
    public static double SpeedKmh(PointOfInterest p1, PointOfInterest p2, double trafficFactor, double defaultSpeed) {
        double openRoadSpeed = defaultSpeed / trafficFactor;

        boolean isP1City = p1 instanceof City;
        boolean isP2City = p2 instanceof City;

        boolean isP1VirtualPoint = p1 instanceof VirtualPoint;
        boolean isP2VirtualPoint = p2 instanceof VirtualPoint;

        if (isP1City && isP2City) {
            throw new ServiceException(p1.getName() + " and " + p2.getName() + " are both cities, thus there cannot be an edge between them");
        }

        if (isP1City) {
            if (!isP2VirtualPoint) {
                throw new ServiceException(p1.getName() + " is a city but " + p2.getName() + " is not a VirtualPoint");
            }
        }

        else if (isP2City) {
            if (!isP1VirtualPoint) {
                throw new ServiceException(p2.getName() + " is a city but " + p1.getName() + " is not a VirtualPoint");
            }
        }

        return openRoadSpeed;
    }

    /**
     * Creates a new virtual point at a given distance from p1
     * @param p1 The first point of interest
     * @param p2 The second point of interest
     * @param distanceFromP1 The distance from p1 where the point is created
     * @return The new virtual point
     */
    public static VirtualPoint createVirtualPointAtDistance(PointOfInterest p1, PointOfInterest p2, double distanceFromP1) {
        try {
            double[] coordinates = Physics.virtualPointCoordinates(p1.getX(), p1.getY(), p2.getX(), p2.getY(), distanceFromP1);
            return new VirtualPoint(p1.getName(), coordinates[0], coordinates[1]);
        }

        catch (Exception e) {
            throw new ServiceException(e.getMessage());
        }
    }

    public static double getTotalMinutesForCharging(double currentFuel, GasStation gasStation, Vehicle vehicle) {
        if (gasStation.getChargingPowerKw() == 0) {
            throw new ServiceException("Charging power is zero");
        }

        double acceptedPowerKw = gasStation.getChargingPowerKw() * EnergyModel.getChargingPowerFactor();
        return (vehicle.getUsableCapacity() - currentFuel) / acceptedPowerKw * 60;
    }
}