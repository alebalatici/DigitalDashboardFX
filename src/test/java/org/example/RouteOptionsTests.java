package org.example;

import org.example.algorithms.PathResult;
import org.example.algorithms.RouteOptions;
import org.example.calculations.Edge;
import org.example.calculations.RoutingCriterion;
import org.example.core.City;
import org.example.core.PointOfInterest;
import org.example.core.Vehicle;
import org.example.core.VirtualPoint;
import org.example.session.AppSessionTelemetryPreferences;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RouteOptionsTests {
    private final City source = new City("A", "X", 45, 20, 1, 1);
    private final City middle = new City("B", "X", 45.5, 20.5, 1, 1);
    private final City destination = new City("C", "X", 46, 21, 1, 1);

    private PathResult route(PointOfInterest... points) {
        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i + 1 < points.length; i++) {
            edges.add(new Edge(points[i], points[i + 1]));
        }
        return new PathResult(edges, 1, 1, 1, Map.of(), Map.of());
    }

    private RouteOptions options(PathResult minTime, PathResult minDistance, PathResult bestServices) {
        Map<RoutingCriterion, PathResult> routes = new EnumMap<>(RoutingCriterion.class);
        routes.put(RoutingCriterion.MIN_TIME, minTime);
        routes.put(RoutingCriterion.MIN_DISTANCE, minDistance);
        routes.put(RoutingCriterion.BEST_SERVICES, bestServices);
        return new RouteOptions(routes);
    }

    @Test
    void testMissingRouteDoesNotBlockTheOthers() {
        RouteOptions options = options(null, route(source, destination), route(source, middle, destination));

        assertFalse(options.hasRoute(RoutingCriterion.MIN_TIME));
        assertEquals(RoutingCriterion.MIN_DISTANCE, options.getDefaultCriterion(RoutingCriterion.MIN_TIME));
        assertEquals(RoutingCriterion.BEST_SERVICES, options.getDefaultCriterion(RoutingCriterion.BEST_SERVICES));
        assertNull(options.getSameAs(RoutingCriterion.MIN_DISTANCE));
        assertNull(options.getSameAs(RoutingCriterion.BEST_SERVICES));
    }

    @Test
    void testIdenticalRoutes() {
        RouteOptions options = options(route(source, middle, destination), route(source, destination), route(source, middle, destination));

        assertNull(options.getSameAs(RoutingCriterion.MIN_TIME));
        assertNull(options.getSameAs(RoutingCriterion.MIN_DISTANCE));
        assertEquals(RoutingCriterion.MIN_TIME, options.getSameAs(RoutingCriterion.BEST_SERVICES));
    }

    @Test
    void testNoRoutes() {
        RouteOptions options = options(null, null, null);

        assertTrue(options.isEmpty());
        assertNull(options.getDefaultCriterion(RoutingCriterion.MIN_TIME));
        assertNull(options.getSameAs(RoutingCriterion.MIN_DISTANCE));
    }

    @Test
    void testComputeRestoresTheCriterion() {
        AppSessionTelemetryPreferences preferences = AppSessionTelemetryPreferences.getInstance();
        RoutingCriterion initialCriterion = preferences.getRoutingCriterion();
        VirtualPoint boundary = new VirtualPoint("A", 45.5, 20.5);
        Map<PointOfInterest, List<Edge>> adjacencyList = Map.of(source, List.of(new Edge(source, boundary)), boundary, List.of(new Edge(boundary, destination)));
        Vehicle vehicle = new Vehicle(1, "Dacia", "Duster", 2022, 4500, Vehicle.EngineType.ICE_DIESEL, 50);

        try {
            preferences.setRoutingCriterion(RoutingCriterion.BEST_SERVICES);
            RouteOptions options = RouteOptions.compute(adjacencyList, source, destination, LocalDateTime.of(2026, 12, 28, 9, 0), vehicle);

            assertEquals(RoutingCriterion.BEST_SERVICES, preferences.getRoutingCriterion());
            assertEquals(List.of(source, boundary, destination), options.getRoute(RoutingCriterion.MIN_TIME).getPointsOfInterest());
            assertEquals(RoutingCriterion.MIN_TIME, options.getSameAs(RoutingCriterion.BEST_SERVICES));
        }

        finally {
            preferences.setRoutingCriterion(initialCriterion);
        }
    }
}
