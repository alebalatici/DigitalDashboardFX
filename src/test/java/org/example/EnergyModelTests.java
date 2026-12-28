package org.example;

import org.example.algorithms.Dijkstra;
import org.example.algorithms.PathResult;
import org.example.calculations.*;
import org.example.core.*;
import org.example.session.AppSessionNavigation;
import org.example.session.AppSessionTelemetryPreferences;
import org.example.session.AppSessionTripConditions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class EnergyModelTests {
    private static final double SPEED = 100;

    private final AppSessionTripConditions conditions = AppSessionTripConditions.getInstance();
    private final AppSessionTelemetryPreferences preferences = AppSessionTelemetryPreferences.getInstance();
    private final Vehicle electric = new Vehicle(1, "Brand1", "Model1", 2020, 0, Vehicle.EngineType.ELECTRIC, 80);
    private final Vehicle diesel = new Vehicle(2, "Brand2", "Model2", 2020, 0, Vehicle.EngineType.ICE_DIESEL, 50);

    @BeforeEach
    @AfterEach
    void resetSession() {
        conditions.setExtraLoadKg(0);
        conditions.setRoofLoad(RoofLoad.NONE);
        conditions.setTyrePressurePercent(100);
        conditions.setAmbientTemperature(20);
        preferences.setDistancePreference(DistancePreference.MEDIUM);
        preferences.setMaxDriveHoursBeforeRest(4);
        preferences.setMaxDriveHoursBeforeHotel(12.5);
        AppSessionNavigation.getInstance().setMaxSpeedLimit(130);
    }

    private double consumption(Vehicle vehicle) {
        return EnergyModel.getConsumptionPer100Km(vehicle, SPEED);
    }

    private void assertIncreases(Runnable change, double minRatio, double maxRatio) {
        for (Vehicle vehicle : new Vehicle[]{electric, diesel}) {
            resetSession();
            double before = consumption(vehicle);
            change.run();
            double ratio = consumption(vehicle) / before;
            assertTrue(ratio >= minRatio && ratio <= maxRatio, vehicle.getEngineType() + " ratio: " + ratio);
        }
    }

    @Test
    void testReferenceConditionsKeepTheBaseConsumption() {
        assertEquals(18, EnergyModel.getConsumptionPer100Km(electric, EnergyModel.REFERENCE_SPEED), 1e-9);
        assertEquals(6, EnergyModel.getConsumptionPer100Km(diesel, EnergyModel.REFERENCE_SPEED), 1e-9);
        assertEquals(1, EnergyModel.getChargingPowerFactor());
    }

    @Test
    void testLoadAndEnvironmentIncreaseConsumption() {
        assertIncreases(() -> conditions.setExtraLoadKg(400), 1.03, 1.12);
        assertIncreases(() -> conditions.setRoofLoad(RoofLoad.ROOF_BOX), 1.08, 1.20);
        assertIncreases(() -> conditions.setTyrePressurePercent(80), 1.01, 1.06);
        assertIncreases(() -> conditions.setAmbientTemperature(-10), 1.03, 1.30);
        assertIncreases(() -> conditions.setAmbientTemperature(40), 1.001, 1.10);
    }

    @Test
    void testDragMattersMoreAtHighSpeed() {
        assertTrue(EnergyModel.getConsumptionPer100Km(electric, 130) > 1.3 * EnergyModel.getConsumptionPer100Km(electric, 90));

        double slow = EnergyModel.getConsumptionPer100Km(electric, 60);
        double fast = EnergyModel.getConsumptionPer100Km(electric, 130);
        conditions.setRoofLoad(RoofLoad.ROOF_BOX);
        double slowRatio = EnergyModel.getConsumptionPer100Km(electric, 60) / slow;
        double fastRatio = EnergyModel.getConsumptionPer100Km(electric, 130) / fast;
        assertTrue(fastRatio > slowRatio);
    }

    @Test
    void testMileageIncreasesConsumption() {
        double before = consumption(diesel);
        diesel.setTotalKilometres(200000);
        assertEquals(1.04, consumption(diesel) / before, 0.001);
        diesel.setTotalKilometres(2000000);
        assertEquals(1.10, consumption(diesel) / before, 0.001);
    }

    @Test
    void testBatteryHealthReducesOnlyTheElectricCapacity() {
        double range = EnergyModel.getRangeKm(electric, SPEED);
        electric.setBatteryHealth(75);
        electric.setCurrentFuel(40);
        diesel.setBatteryHealth(75);

        assertEquals(60, electric.getUsableCapacity(), 1e-9);
        assertEquals(30, electric.getUsableFuel(), 1e-9);
        assertEquals(0.75 * range, EnergyModel.getRangeKm(electric, SPEED), 1e-6);
        assertEquals(50, diesel.getUsableCapacity());
    }

    @Test
    void testColdAndHeatSlowDownCharging() {
        GasStation station = new GasStation("Station", "Country", 45, 20, 30, true, 100);
        double minutes = CalculationsService.getTotalMinutesForCharging(20, station, electric);
        assertEquals(36, minutes, 1e-9);

        conditions.setAmbientTemperature(-10);
        assertEquals(36 / 0.625, CalculationsService.getTotalMinutesForCharging(20, station, electric), 1e-9);
        conditions.setAmbientTemperature(42);
        assertTrue(CalculationsService.getTotalMinutesForCharging(20, station, electric) > minutes);
    }

    @Test
    void testSpeedLimitAndPreferenceApplyToAnExistingEdge() {
        Hotel hotel = new Hotel("Hotel", "Country", 45, 20, 480, 3);
        Restaurant restaurant = new Restaurant("Restaurant", "Country", 45, 21, 60, "Type", 4);
        Edge edge = new Edge(hotel, restaurant);
        double medium = edge.getSpeedKmh();

        preferences.setDistancePreference(DistancePreference.SHORT);
        assertEquals(20, (medium - edge.getSpeedKmh()) * edge.getTrafficFactorArrivalTime(LocalDateTime.now()), 1e-6);

        double fuel = edge.getFuelConsumption(electric);
        AppSessionNavigation.getInstance().setMaxSpeedLimit(45);
        assertEquals(45, edge.getSpeedKmh());
        assertEquals(edge.getDistanceKm() / 45, edge.getDrivingTime(), 1e-9);
        assertTrue(edge.getFuelConsumption(electric) < fuel);
    }

    /**
     * The same graph, with the same traffic: only the settings are different
     */
    @Test
    void testSettingsChangeTheRoute() {
        City start = new City("Start", "Country", 45.0, 20.0, 1.0, 1.0);
        City end = new City("End", "Country", 45.0, 24.7, 1.0, 1.0);
        GasStation station = new GasStation("Station", "Country", 45.0, 22.16, 10, true, 100);
        VirtualPoint exit = CalculationsService.createVirtualPointAtDistance(start, station, 10);
        VirtualPoint entry = CalculationsService.createVirtualPointAtDistance(end, station, 10);

        Graph graph = new Graph();
        graph.addUndirectedEdge(start, exit);
        graph.addUndirectedEdge(exit, station);
        graph.addUndirectedEdge(station, entry);
        graph.addUndirectedEdge(entry, end);

        //With any traffic, it is enough to reach the station, but the vehicle arrives there with less than 30%
        electric.setFuelCapacity(100);
        electric.setCurrentFuel(48.5);

        PathResult reference = findRoute(graph, start, end);
        assertNotNull(reference);

        conditions.setAmbientTemperature(-10);
        PathResult winter = findRoute(graph, start, end);
        assertNotNull(winter);
        assertTrue(winter.getTotalHours() > reference.getTotalHours());
        conditions.setAmbientTemperature(20);

        AppSessionNavigation.getInstance().setMaxSpeedLimit(50);
        PathResult limited = findRoute(graph, start, end);
        assertNotNull(limited);
        assertTrue(limited.getTotalHours() > limited.getTotalKm() / 50);
        AppSessionNavigation.getInstance().setMaxSpeedLimit(130);

        //Half of the charge is not enough to reach the station
        electric.setBatteryHealth(50);
        assertNull(findRoute(graph, start, end));
    }

    private PathResult findRoute(Graph graph, City start, City end) {
        return Dijkstra.dijkstra(graph.getAdjacencyList(), start, end, LocalDateTime.of(2026, 9, 4, 8, 0), electric);
    }

    @Test
    void testInvalidConditionIsNotSaved() {
        VehicleService srvVehicle = new VehicleService(null, new VehicleValidator());
        assertThrows(ServiceException.class, () -> srvVehicle.modifyVehicleCondition(electric, 20, 1000));
        assertEquals(100, electric.getBatteryHealth());
        assertEquals(0, electric.getTotalKilometres());

        srvVehicle.modifyVehicleCondition(electric, 85, 1000);
        assertEquals(85, electric.getBatteryHealth());
        assertEquals(1000, electric.getTotalKilometres());
    }
}
