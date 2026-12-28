package org.example.core;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Vehicle {
    /**
     * The battery health limits, in percentages: below the minimum a traction battery is considered at its end of life
     */
    public static final double MIN_BATTERY_HEALTH = 50;
    public static final double MAX_BATTERY_HEALTH = 100;

    //Extra consumption for each 100000 km (friction, compression loss). An electric drivetrain has far fewer moving parts
    private static final double COMBUSTION_WEAR = 0.02;
    private static final double ELECTRIC_WEAR = 0.005;
    private static final double MAX_WEAR = 0.10;

    public enum EngineType { ICE_GASOLINE, ICE_DIESEL, ELECTRIC }

    private final int id;
    private final String brand;
    private final String model;
    private final int releaseYear;
    private int totalKilometres;
    private final EngineType engineType;

    private double fuelCapacity;
    private double baseConsumption; //base consumption for 100 km

    private double currentFuel;
    private double currentSpeed;
    private double currentRpm;
    private double engineTemperature;

    private double batteryHealth = 100;

    @JsonCreator
    public Vehicle(
            @JsonProperty("id") int id,
            @JsonProperty("brand") String brand,
            @JsonProperty("model") String model,
            @JsonProperty("releaseYear") int releaseYear,
            @JsonProperty("totalKilometres") int totalKilometres,
            @JsonProperty("engineType") EngineType engineType,
            @JsonProperty("fuelCapacity") double fuelCapacity)
            {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.releaseYear = releaseYear;
        this.totalKilometres = totalKilometres;
        this.engineType = engineType;
        this.fuelCapacity = fuelCapacity;

        this.currentFuel = fuelCapacity;
        this.baseConsumption = getDefaultBaseConsumption(engineType);

        this.currentSpeed = 0.0;
        if (engineType == EngineType.ELECTRIC) {
            this.currentRpm = 0.0;
        }
        else {
            this.currentRpm = 800;
        }
        this.engineTemperature = 20.0;
    }

    public Vehicle(Vehicle ot) {
        this.id = ot.id;
        this.brand = ot.brand;
        this.model = ot.model;
        this.releaseYear = ot.releaseYear;
        this.totalKilometres = ot.totalKilometres;
        this.engineType = ot.engineType;
        this.fuelCapacity = ot.fuelCapacity;
        this.currentFuel = ot.currentFuel;
        this.currentSpeed = ot.currentSpeed;
        this.currentRpm = ot.currentRpm;
        this.engineTemperature = ot.engineTemperature;
        this.baseConsumption = ot.baseConsumption;
        this.batteryHealth = ot.batteryHealth;
    }

    /**
     * Estimated consumption for 100 km (kWh for electric vehicles, litres otherwise), used when the data doesn't specify one
     */
    private static double getDefaultBaseConsumption(EngineType engineType) {
        if (engineType == EngineType.ELECTRIC) {
            return 18.0;
        }

        else if (engineType == EngineType.ICE_DIESEL) {
            return 6.0;
        }

        return 7.0;
    }

    public int getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public int getTotalKilometres() {
        return totalKilometres;
    }

    public void setTotalKilometres(int totalKilometres) {
        this.totalKilometres = totalKilometres;
    }


    public EngineType getEngineType() {
        return engineType;
    }


    public double getFuelCapacity() {
        return fuelCapacity;
    }

    public void setFuelCapacity(double fuelCapacity) {
        this.fuelCapacity = fuelCapacity;
    }


    public double getCurrentFuel() {
        return currentFuel;
    }

    public void setCurrentFuel(double currentFuel) {
        this.currentFuel = currentFuel;
    }


    public double getCurrentSpeed() {
        return currentSpeed;
    }

    public void setCurrentSpeed(double speed) {
        this.currentSpeed = speed;
    }


    public double getCurrentRpm() {
        return currentRpm;
    }

    public void setCurrentRpm(double rpm) {
        this.currentRpm = rpm;
    }


    public double getEngineTemperature() {
        return engineTemperature;
    }

    public void setEngineTemperature(double temperature) {
        this.engineTemperature = temperature;
    }


    public double getBaseConsumption() {
        return  baseConsumption;
    }

    public void setBaseConsumption(double baseConsumption) {
        this.baseConsumption = baseConsumption;
    }


    public double getBatteryHealth() {
        return batteryHealth;
    }

    public void setBatteryHealth(double batteryHealth) {
        this.batteryHealth = batteryHealth;
    }


    @JsonIgnore
    public String getStringSearching() {
        return brand + " " + model + " " + releaseYear;
    }

    @JsonIgnore
    public String getStringEngineType() {
        if (engineType == EngineType.ELECTRIC) {
            return "ELECTRIC";
        }

        else if (engineType == EngineType.ICE_GASOLINE) {
            return "GASOLINE";
        }

        else if (engineType == EngineType.ICE_DIESEL) {
            return "DIESEL";
        }

        else return "UNKNOWN";
    }

    /**
     * The base consumption increased by the wear that comes with the total kilometres
     */
    @JsonIgnore
    public double getEffectiveBaseConsumption() {
        double wearRate = engineType == EngineType.ELECTRIC ? ELECTRIC_WEAR : COMBUSTION_WEAR;
        double wear = Math.min(MAX_WEAR, wearRate * totalKilometres / 100000);
        return baseConsumption * (1 + wear);
    }

    /**
     * The part of the rated capacity that can still be used (0 - 1). Only a traction battery loses capacity, not a fuel tank
     */
    private double getUsableFraction() {
        if (engineType != EngineType.ELECTRIC) {
            return 1;
        }
        return Math.max(MIN_BATTERY_HEALTH, Math.min(MAX_BATTERY_HEALTH, batteryHealth)) / 100;
    }

    @JsonIgnore
    public double getUsableCapacity() {
        return fuelCapacity * getUsableFraction();
    }

    /**
     * The energy available at departure. The charge level is relative, so a full battery means a full usable capacity
     */
    @JsonIgnore
    public double getUsableFuel() {
        return currentFuel * getUsableFraction();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return id == vehicle.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}