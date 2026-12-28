package org.example.calculations;

import org.example.core.Vehicle;
import org.example.session.AppSessionTripConditions;

/**
 * How the speed, the load and the environment change the consumption and the charging.
 * The base consumption of a vehicle is the one at REFERENCE_SPEED, on a flat road, at REFERENCE_TEMPERATURE, with only the driver.
 * It is split into three parts, and each condition changes only the part that it physically affects:
 * - aerodynamic drag: grows with the square of the speed and with the density of the air
 * - rolling resistance: grows with the mass, and with tyres that are not inflated enough
 * - fixed losses (engine friction, electronics): constant in time, so for each km they decrease with the speed
 */
public class EnergyModel {
    public static final double REFERENCE_SPEED = 90;
    public static final double REFERENCE_TEMPERATURE = 20;

    private static final double ELECTRIC_DRAG_SHARE = 0.50;
    private static final double ELECTRIC_ROLLING_SHARE = 0.42;
    private static final double COMBUSTION_DRAG_SHARE = 0.46;
    private static final double COMBUSTION_ROLLING_SHARE = 0.29;

    private static final double ELECTRIC_MASS_KG = 1950;
    private static final double COMBUSTION_MASS_KG = 1500;

    private static final double TYRE_PRESSURE_EXPONENT = -0.4;
    private static final double KELVIN_OFFSET = 273.15;

    //The cabin needs no energy between these temperatures
    private static final double HEATING_BELOW = 18;
    private static final double COOLING_ABOVE = 24;
    private static final double HEATING_KW_PER_DEGREE = 0.12;
    private static final double COOLING_KW_PER_DEGREE = 0.10;
    private static final double MAX_CLIMATE_KW = 5;
    //The fuel burned by a combustion engine for 1 kWh of mechanical work
    private static final double LITRES_PER_KWH = 0.33;

    private static final double COLD_BATTERY_BELOW = 15;
    private static final double HOT_BATTERY_ABOVE = 35;
    private static final double COLD_CHARGING_LOSS = 0.015;
    private static final double HOT_CHARGING_LOSS = 0.02;
    private static final double MIN_CHARGING_FACTOR = 0.4;

    private EnergyModel() {}

    private static boolean isElectric(Vehicle vehicle) {
        return vehicle.getEngineType() == Vehicle.EngineType.ELECTRIC;
    }

    /**
     * The consumption for driving at a constant speed, relative to the base consumption (1 for the reference conditions)
     */
    static double getRoadLoadFactor(Vehicle vehicle, double speedKmh) {
        AppSessionTripConditions conditions = AppSessionTripConditions.getInstance();
        double dragShare = isElectric(vehicle) ? ELECTRIC_DRAG_SHARE : COMBUSTION_DRAG_SHARE;
        double rollingShare = isElectric(vehicle) ? ELECTRIC_ROLLING_SHARE : COMBUSTION_ROLLING_SHARE;
        double massKg = isElectric(vehicle) ? ELECTRIC_MASS_KG : COMBUSTION_MASS_KG;
        double relativeSpeed = speedKmh / REFERENCE_SPEED;

        double airDensity = (KELVIN_OFFSET + REFERENCE_TEMPERATURE) / (KELVIN_OFFSET + conditions.getAmbientTemperature());
        double drag = dragShare * relativeSpeed * relativeSpeed * airDensity * (1 + conditions.getRoofLoad().getAddedDrag());

        double massFactor = (massKg + conditions.getExtraLoadKg()) / massKg;
        double tyreFactor = Math.pow(conditions.getTyrePressurePercent() / 100, TYRE_PRESSURE_EXPONENT);
        double rolling = rollingShare * massFactor * tyreFactor;

        double fixedLosses = (1 - dragShare - rollingShare) / relativeSpeed;
        return drag + rolling + fixedLosses;
    }

    /**
     * The energy used in an hour by the cabin's heating or cooling, in kWh or litres.
     * A combustion engine heats the cabin with its waste heat, so only its air conditioning uses fuel.
     */
    static double getClimateConsumptionPerHour(Vehicle vehicle) {
        double temperature = AppSessionTripConditions.getInstance().getAmbientTemperature();
        double coolingKw = Math.min(MAX_CLIMATE_KW, COOLING_KW_PER_DEGREE * Math.max(0, temperature - COOLING_ABOVE));

        if (isElectric(vehicle)) {
            double heatingKw = Math.min(MAX_CLIMATE_KW, HEATING_KW_PER_DEGREE * Math.max(0, HEATING_BELOW - temperature));
            return heatingKw + coolingKw;
        }
        return coolingKw * LITRES_PER_KWH;
    }

    /**
     * @param trafficFactor The extra consumption of the stop-and-go driving. It doesn't affect the climate, which depends only on time
     * @return The kWh or litres used for the distance
     */
    public static double getConsumption(Vehicle vehicle, double distanceKm, double speedKmh, double trafficFactor) {
        double driving = distanceKm / 100 * vehicle.getEffectiveBaseConsumption() * getRoadLoadFactor(vehicle, speedKmh) * trafficFactor;
        double climate = distanceKm / speedKmh * getClimateConsumptionPerHour(vehicle);
        return driving + climate;
    }

    public static double getConsumptionPer100Km(Vehicle vehicle, double speedKmh) {
        return getConsumption(vehicle, 100, speedKmh, 1);
    }

    /**
     * The distance that can be driven with the full usable capacity, at a constant speed
     */
    public static double getRangeKm(Vehicle vehicle, double speedKmh) {
        return vehicle.getUsableCapacity() / getConsumptionPer100Km(vehicle, speedKmh) * 100;
    }

    /**
     * The part of the station's power that the battery accepts at the ambient temperature
     */
    public static double getChargingPowerFactor() {
        double temperature = AppSessionTripConditions.getInstance().getAmbientTemperature();
        double loss = COLD_CHARGING_LOSS * Math.max(0, COLD_BATTERY_BELOW - temperature)
                + HOT_CHARGING_LOSS * Math.max(0, temperature - HOT_BATTERY_ABOVE);
        return Math.max(MIN_CHARGING_FACTOR, 1 - loss);
    }
}
