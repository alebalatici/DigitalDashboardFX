package org.example.session;

import org.example.calculations.RoofLoad;

/**
 * The load and the environment of the journey. The initial values are the reference ones, for which the consumption is the base one.
 */
public class AppSessionTripConditions {
    private static AppSessionTripConditions instance;

    private double extraLoadKg = 0;
    private RoofLoad roofLoad = RoofLoad.NONE;
    private double tyrePressurePercent = 100;
    private double ambientTemperature = 20;

    private AppSessionTripConditions() {}

    public static synchronized AppSessionTripConditions getInstance() {
        if (instance == null) {
            instance = new AppSessionTripConditions();
        }
        return instance;
    }

    public double getExtraLoadKg() {
        return extraLoadKg;
    }

    public void setExtraLoadKg(double extraLoadKg) {
        this.extraLoadKg = extraLoadKg;
    }

    public RoofLoad getRoofLoad() {
        return roofLoad;
    }

    public void setRoofLoad(RoofLoad roofLoad) {
        this.roofLoad = roofLoad;
    }

    public double getTyrePressurePercent() {
        return tyrePressurePercent;
    }

    public void setTyrePressurePercent(double tyrePressurePercent) {
        this.tyrePressurePercent = tyrePressurePercent;
    }

    public double getAmbientTemperature() {
        return ambientTemperature;
    }

    public void setAmbientTemperature(double ambientTemperature) {
        this.ambientTemperature = ambientTemperature;
    }
}
