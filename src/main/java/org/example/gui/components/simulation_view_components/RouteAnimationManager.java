package org.example.gui.components.simulation_view_components;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Transition;
import javafx.scene.layout.Pane;
import javafx.scene.shape.*;
import javafx.scene.text.Text;
import org.example.calculations.Edge;
import org.example.core.City;
import org.example.core.GasStation;
import org.example.core.Hotel;
import org.example.core.PointOfInterest;
import org.example.core.RestStation;
import org.example.core.Restaurant;
import org.example.core.VirtualPoint;
import org.example.gui.views.SimulationView;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RouteAnimationManager
{
    //A stop has its own scale (milliseconds for each simulated minute) and an upper limit, so that a night at a hotel doesn't look frozen
    private static final double STOP_SPEED_FACTOR = 50.0;
    private static final double STOP_PAUSE_SECONDS = 3.0;
    private static final double SPINNER_FRAMES_PER_SECOND = 8.0;

    private final List<Edge> edges;
    private final Map<PointOfInterest, LocalDateTime> arrivalTimes;
    private final Map<PointOfInterest, Double> departureFuel;
    private final List<MapPoint> mappedPoints;
    private final Pane canvas;
    private final TerminalLogService terminalLogService;

    private final Map<PointOfInterest, Text> pointLabels = new HashMap<>();
    private Circle vehicleMarker;

    private final TelemetryPanel telemetryPanel;

    public RouteAnimationManager(Pane canvas, List<Edge> edges, Map<PointOfInterest, LocalDateTime> arrivalTimes, Map<PointOfInterest, Double> departureFuel, List<MapPoint> mappedPoints, TerminalLogService terminalLogService, TelemetryPanel telemetryPanel) {
        this.edges = edges;
        this.arrivalTimes = arrivalTimes;
        this.departureFuel = departureFuel;
        this.mappedPoints = mappedPoints;
        this.canvas = canvas;
        this.terminalLogService = terminalLogService;
        this.telemetryPanel = telemetryPanel;
    }

    public void drawSegments() {
        for (int i = 0; i < edges.size(); i++) {
            Edge edge = edges.get(i);
            MapPoint startMp = mappedPoints.get(i);
            MapPoint endMp = mappedPoints.get(i + 1);

            LocalDateTime arrival = arrivalTimes.get(edge.getDestination());
            double trafficFactor = edge.getTrafficFactorArrivalTime(arrival);
            String strokeColor = getTrafficColor(trafficFactor);

            Line segmentLine = new Line(startMp.getX(), startMp.getY(), endMp.getX(), endMp.getY());
            segmentLine.setStyle("-fx-stroke: " + strokeColor + "; -fx-stroke-width: 4px; -fx-stroke-linecap: round;");

            canvas.getChildren().add(segmentLine);
        }
    }

    public static String getTrafficColor(double trafficFactor) {
        if (trafficFactor <= 1.15) {
            return "#00FF66";
        }

        else if (trafficFactor <= 1.45) {
            return "#FF9900";
        }

        else {
            return "#FF0055";
        }
    }

    public void drawPinsAndTags() {
        pointLabels.clear();
        for (MapPoint mapPoint : mappedPoints) {
            PointOfInterest poi = mapPoint.getPointOfInterest();
            boolean isCity = poi instanceof City;
            boolean isVirtualPoint = poi instanceof VirtualPoint;

            Circle nodePin = new Circle(isCity ? 5.5 : 3.5);
            nodePin.setCenterX(mapPoint.getX());
            nodePin.setCenterY(mapPoint.getY());

            if (isCity) nodePin.getStyleClass().add("map-node-pin-city");
            else nodePin.getStyleClass().add("map-node-pin-poi");

            canvas.getChildren().add(nodePin);

            if (!isVirtualPoint) {
                Text labelText = new Text(poi.getName());
                labelText.setX(mapPoint.getX() + 8);
                labelText.setY(mapPoint.getY() - 8);

                if (isCity) {
                    labelText.getStyleClass().add("map-node-label-city");
                    labelText.setVisible(true);
                } else {
                    labelText.getStyleClass().add("map-node-label-poi");
                    labelText.setVisible(false);
                }
                canvas.getChildren().add(labelText);
                pointLabels.put(poi, labelText);
            }
        }
    }

    public void resetMarkerPosition() {
        if (vehicleMarker != null && !mappedPoints.isEmpty()) {
            MapPoint startPoint = mappedPoints.get(0);
            vehicleMarker.setTranslateX(startPoint.getX());
            vehicleMarker.setTranslateY(startPoint.getY());
        }
    }

    private void setupMarker() {
        vehicleMarker = new Circle(7);
        vehicleMarker.getStyleClass().add("map-vehicle-marker");

        MapPoint startPoint = mappedPoints.get(0);
        vehicleMarker.setTranslateX(startPoint.getX());
        vehicleMarker.setTranslateY(startPoint.getY());

        canvas.getChildren().add(vehicleMarker);
    }

    private void onPointReached(PointOfInterest point, LocalDateTime arrivalTime, double stopMinutes) {
        resetPoiLabelsVisibility();

        Text pointLabel = pointLabels.get(point);
        if (pointLabel != null) {
            pointLabel.setVisible(true);
        }

        if (terminalLogService != null) {
            StringBuilder msg = new StringBuilder();
            msg.append("REACHED ").append(point.getName());
            //The name of a VirtualPoint already says that it is a boundary
            if (!(point instanceof VirtualPoint)) {
                msg.append(", ").append(point.getCountry());
                msg.append(" [").append(point.getType().replace('_', ' ')).append("]");
            }

            String colorHex = getPointColor(point);
            terminalLogService.logSimulatedEvent(arrivalTime, msg.toString(), colorHex);

            if (stopMinutes > 0) {
                terminalLogService.logPause(arrivalTime, stopMinutes, colorHex);
            }
        }
    }

    private String getPointColor(PointOfInterest point) {
        if (point instanceof City) {
            return TerminalLogService.COLOR_DEFAULT;
        }

        else if (point instanceof GasStation) {
            return TerminalLogService.COLOR_GAS_STATION;
        }

        else if (point instanceof Hotel) {
            return TerminalLogService.COLOR_HOTEL;
        }

        else if (point instanceof Restaurant) {
            return TerminalLogService.COLOR_RESTAURANT;
        }

        return TerminalLogService.COLOR_MUTED;
    }

    private static double getTotalMinutes(Edge edge, Map<PointOfInterest, LocalDateTime> arrivalTimes) {
        LocalDateTime startTime = arrivalTimes.get(edge.getSource());
        LocalDateTime endTime = arrivalTimes.get(edge.getDestination());

        if (startTime != null && endTime != null && startTime.isBefore(endTime)) {
            return Duration.between(startTime, endTime).toSeconds() / 60.0;
        }
        return 10;
    }

    /**
     * The minutes spent at the source of the edge before leaving: the time between the two arrivals, without the drive.
     * An edge that leaves a RestStation never touches a City, so its driving time has no congestion factor.
     */
    public static double getStopMinutes(Edge edge, Map<PointOfInterest, LocalDateTime> arrivalTimes) {
        if (!(edge.getSource() instanceof RestStation)) {
            return 0;
        }

        double stopMinutes = getTotalMinutes(edge, arrivalTimes) - edge.getDrivingTime() * 60;
        //Less than half a minute is only the rounding of the arrival times
        return stopMinutes < 0.5 ? 0 : stopMinutes;
    }

    /**
     * The fuel level at the end of the edge, before a possible refuel (departureFuel already includes the refuel)
     */
    private double getArrivalFuel(Edge edge) {
        if (edge.getDestination() instanceof GasStation && telemetryPanel != null) {
            return departureFuel.get(edge.getSource()) - edge.getFuelConsumption(telemetryPanel.getActiveVehicle());
        }
        return departureFuel.get(edge.getDestination());
    }

    /**
     * Keeps the vehicle in place, while the fuel level goes from the arrival level to the departure level
     */
    private Transition createStopAnimation(double stopMinutes, double arrivalFuel, double leavingFuel, double travelledKm) {
        double pauseSeconds = Math.min(stopMinutes * STOP_SPEED_FACTOR / 1000, STOP_PAUSE_SECONDS);

        return new Transition() {
            {
                setCycleDuration(javafx.util.Duration.seconds(pauseSeconds));
                setInterpolator(Interpolator.LINEAR);
            }

            @Override
            protected void interpolate(double progress) {
                if (telemetryPanel != null) {
                    telemetryPanel.updateProgress(arrivalFuel + (leavingFuel - arrivalFuel) * progress, travelledKm);
                }

                if (terminalLogService != null) {
                    terminalLogService.updatePause(progress, (int) (progress * pauseSeconds * SPINNER_FRAMES_PER_SECOND));
                }
            }
        };
    }

    /**
     * Moves the vehicle along the edge, with the fuel level and the distance following the same progress
     */
    private Transition createSegmentAnimation(MapPoint start, MapPoint end, double durationMillis, double startFuel, double endFuel, double startKm, double distanceKm) {
        return new Transition() {
            {
                setCycleDuration(javafx.util.Duration.millis(durationMillis));
                setInterpolator(Interpolator.LINEAR);
            }

            @Override
            protected void interpolate(double progress) {
                vehicleMarker.setTranslateX(start.getX() + (end.getX() - start.getX()) * progress);
                vehicleMarker.setTranslateY(start.getY() + (end.getY() - start.getY()) * progress);

                if (telemetryPanel != null) {
                    telemetryPanel.updateProgress(startFuel + (endFuel - startFuel) * progress, startKm + distanceKm * progress);
                }
            }
        };
    }

    public void setAnimation(SequentialTransition fullSimulationSequence, double SIMULATION_SPEED_FACTOR) {
        setupMarker();

        fullSimulationSequence.statusProperty().addListener((observable, oldStatus, newStatus) -> {
            if (newStatus == Animation.Status.STOPPED) {
                resetPoiLabelsVisibility();

                if (telemetryPanel != null) {
                    telemetryPanel.resetTelemetry();
                }

                if (terminalLogService != null) {
                    terminalLogService.endPause(false);
                }
            }
        });

        double travelledKm = 0;
        double arrivalFuel = edges.isEmpty() ? 0 : departureFuel.get(edges.get(0).getSource());

        for (int i = 0; i < edges.size(); i++) {
            Edge edge = edges.get(i);
            PointOfInterest source = edge.getSource();

            double stopMinutes = getStopMinutes(edge, arrivalTimes);
            double driveMinutes = Math.max(1, getTotalMinutes(edge, arrivalTimes) - stopMinutes);

            double pointFuel = arrivalFuel;
            double leavingFuel = departureFuel.get(source);
            double speedKmH = edge.getSpeedKmhArrivalTime(arrivalTimes.get(edge.getDestination()));

            PauseTransition pointReachedAnim = new PauseTransition(javafx.util.Duration.millis(1));
            pointReachedAnim.setOnFinished(event -> {
                onPointReached(source, arrivalTimes.get(source), stopMinutes);

                if (telemetryPanel != null) {
                    if (stopMinutes > 0) {
                        telemetryPanel.updateTelemetry(0, pointFuel);
                    }
                    else {
                        telemetryPanel.updateTelemetry(speedKmH, leavingFuel);
                    }
                }
            });
            fullSimulationSequence.getChildren().add(pointReachedAnim);

            if (stopMinutes > 0) {
                Transition stopAnim = createStopAnimation(stopMinutes, arrivalFuel, leavingFuel, travelledKm);
                stopAnim.setOnFinished(event -> {
                    if (terminalLogService != null) {
                        terminalLogService.endPause(true);
                    }

                    if (telemetryPanel != null) {
                        telemetryPanel.updateTelemetry(speedKmH, leavingFuel);
                    }
                });
                fullSimulationSequence.getChildren().add(stopAnim);
            }

            arrivalFuel = getArrivalFuel(edge);
            fullSimulationSequence.getChildren().add(createSegmentAnimation(mappedPoints.get(i), mappedPoints.get(i + 1), driveMinutes * SIMULATION_SPEED_FACTOR, leavingFuel, arrivalFuel, travelledKm, edge.getDistanceKm()));
            travelledKm += edge.getDistanceKm();
        }

        double totalKm = travelledKm;
        if (telemetryPanel != null) {
            telemetryPanel.setRouteDistance(totalKm);
            //After a completed journey, the panel still shows its last values when a new route is set
            telemetryPanel.resetTelemetry();
        }

        fullSimulationSequence.setOnFinished(event -> {
            PointOfInterest lastPoint = mappedPoints.get(mappedPoints.size() - 1).getPointOfInterest();

            if (telemetryPanel != null) {
                telemetryPanel.updateTelemetry(0, departureFuel.get(lastPoint));
                telemetryPanel.updateProgress(departureFuel.get(lastPoint), totalKm);
            }

            if (terminalLogService != null) {
                terminalLogService.logCriticalEvent(arrivalTimes.get(lastPoint), "JOURNEY COMPLETED AT " + lastPoint.getName().toUpperCase(), TerminalLogService.COLOR_SUCCESS);
            }
        });
    }

    private void resetPoiLabelsVisibility() {
        for (Map.Entry<PointOfInterest, Text> entry : pointLabels.entrySet()) {
            boolean isCity = entry.getKey() instanceof City;
            if (!isCity) {
                entry.getValue().setVisible(false);
            }
        }
    }
}