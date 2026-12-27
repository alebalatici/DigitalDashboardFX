package org.example.algorithms;

import org.example.calculations.Edge;
import org.example.calculations.RoutingCriterion;
import org.example.core.PointOfInterest;
import org.example.core.Vehicle;
import org.example.session.AppSessionTelemetryPreferences;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The routes of the same journey, one for each routing criterion. A criterion without a route doesn't affect the others.
 */
public class RouteOptions {
    /**
     * The order in which the criteria are displayed and tried
     */
    public static final List<RoutingCriterion> CRITERIA = List.of(RoutingCriterion.MIN_TIME, RoutingCriterion.MIN_DISTANCE, RoutingCriterion.BEST_SERVICES);

    private final Map<RoutingCriterion, PathResult> routes;

    public RouteOptions(Map<RoutingCriterion, PathResult> routes) {
        this.routes = new EnumMap<>(RoutingCriterion.class);
        routes.forEach((criterion, route) -> {
            if (route != null && route.getPath() != null && !route.getPath().isEmpty()) {
                this.routes.put(criterion, route);
            }
        });
    }

    /**
     * Dijkstra reads the criterion from the session, so it is changed for each search and restored at the end
     */
    public static RouteOptions compute(Map<PointOfInterest, List<Edge>> adjacencyList, PointOfInterest start, PointOfInterest destination, LocalDateTime startDateTime, Vehicle vehicle) {
        AppSessionTelemetryPreferences preferences = AppSessionTelemetryPreferences.getInstance();
        RoutingCriterion initialCriterion = preferences.getRoutingCriterion();
        Map<RoutingCriterion, PathResult> routes = new EnumMap<>(RoutingCriterion.class);

        try {
            for (RoutingCriterion criterion : CRITERIA) {
                preferences.setRoutingCriterion(criterion);
                routes.put(criterion, Dijkstra.dijkstra(adjacencyList, start, destination, startDateTime, vehicle));
            }
        }

        finally {
            preferences.setRoutingCriterion(initialCriterion);
        }
        return new RouteOptions(routes);
    }

    /**
     * @return The route of the criterion, or null if there isn't one
     */
    public PathResult getRoute(RoutingCriterion criterion) {
        return routes.get(criterion);
    }

    public boolean hasRoute(RoutingCriterion criterion) {
        return routes.containsKey(criterion);
    }

    public boolean isEmpty() {
        return routes.isEmpty();
    }

    /**
     * @return The first criterion, in the display order, that has exactly the same route, or null if the route is different from the previous ones
     */
    public RoutingCriterion getSameAs(RoutingCriterion criterion) {
        for (RoutingCriterion previous : CRITERIA) {
            if (previous == criterion) {
                return null;
            }

            if (isSameRoute(previous, criterion)) {
                return previous;
            }
        }
        return null;
    }

    public boolean isSameRoute(RoutingCriterion first, RoutingCriterion second) {
        return hasRoute(first) && hasRoute(second) && getRoute(first).getPointsOfInterest().equals(getRoute(second).getPointsOfInterest());
    }

    /**
     * @return The preferred criterion if it has a route, otherwise the first one that has, or null if there is no route at all
     */
    public RoutingCriterion getDefaultCriterion(RoutingCriterion preferred) {
        if (hasRoute(preferred)) {
            return preferred;
        }
        return CRITERIA.stream().filter(this::hasRoute).findFirst().orElse(null);
    }
}
