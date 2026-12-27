package org.example.gui.components.navigation_view_components;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableDoubleValue;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import org.example.algorithms.PathResult;
import org.example.algorithms.RouteOptions;
import org.example.calculations.Edge;
import org.example.calculations.Physics;
import org.example.calculations.RoutingCriterion;
import org.example.core.City;
import org.example.core.PointOfInterest;
import org.example.core.VirtualPoint;
import org.example.gui.components.MapMarkers;
import org.example.gui.components.simulation_view_components.RouteAnimationManager;

import java.util.List;
import java.util.function.Consumer;

/**
 * The routes drawn over the SVG map: the selected one with the traffic colors and its markers, the others as thin clickable lines
 */
public class RoutePreviewLayer extends Group {
    private static final Color CASING_COLOR = Color.web("#0A0307");
    private static final Color ALTERNATIVE_COLOR = Color.web("#FFD9E5", 0.8);

    private final Scale markerScale;
    private final ObservableDoubleValue pixelSize;

    public RoutePreviewLayer(Scale markerScale, ObservableDoubleValue pixelSize) {
        this.markerScale = markerScale;
        this.pixelSize = pixelSize;
    }

    public void showRoutes(RouteOptions options, RoutingCriterion selected, Consumer<RoutingCriterion> onRouteClicked) {
        this.getChildren().clear();

        for (RoutingCriterion criterion : RouteOptions.CRITERIA) {
            if (options.hasRoute(criterion) && options.getSameAs(criterion) == null && !options.isSameRoute(criterion, selected)) {
                drawAlternative(options.getRoute(criterion), () -> onRouteClicked.accept(criterion));
            }
        }
        drawSelected(options.getRoute(selected));
    }

    private void drawAlternative(PathResult route, Runnable onClicked) {
        List<PointOfInterest> points = route.getPointsOfInterest();
        Polyline line = createPolyline(points, ALTERNATIVE_COLOR, 2.5);

        //A wide invisible line makes the route easy to click
        Polyline clickArea = createPolyline(points, Color.TRANSPARENT, 16);
        clickArea.setCursor(Cursor.HAND);
        clickArea.setOnMouseClicked(event -> {
            //Dragging the map from this line is not a click
            if (event.isStillSincePress()) {
                onClicked.run();
            }
        });
        clickArea.setOnMouseEntered(event -> line.setStroke(Color.WHITE));
        clickArea.setOnMouseExited(event -> line.setStroke(ALTERNATIVE_COLOR));

        this.getChildren().addAll(createPolyline(points, CASING_COLOR, 5), line, clickArea);
    }

    private void drawSelected(PathResult route) {
        this.getChildren().add(createPolyline(route.getPointsOfInterest(), CASING_COLOR, 9));

        for (Edge edge : route.getPath()) {
            double[] start = Physics.convertToSvg(edge.getSource().getX(), edge.getSource().getY());
            double[] end = Physics.convertToSvg(edge.getDestination().getX(), edge.getDestination().getY());

            double trafficFactor = edge.getTrafficFactorArrivalTime(route.getArrivalTimes().get(edge.getDestination()));
            Line segment = new Line(start[0], start[1], end[0], end[1]);
            segment.setStroke(Color.web(RouteAnimationManager.getTrafficColor(trafficFactor)));
            segment.setStrokeLineCap(StrokeLineCap.ROUND);
            segment.strokeWidthProperty().bind(Bindings.multiply(4.5, pixelSize));
            this.getChildren().add(segment);
        }

        //The origin and the destination already have their own pins
        List<Edge> path = route.getPath();
        for (int i = 1; i < path.size(); i++) {
            Edge leavingEdge = path.get(i);
            PointOfInterest point = leavingEdge.getSource();
            if (point instanceof VirtualPoint) {
                continue;
            }

            boolean isStop = RouteAnimationManager.getStopMinutes(leavingEdge, route.getArrivalTimes()) > 0;
            addMarker(point, isStop ? MapMarkers.createPin(point, 0.85) : MapMarkers.createDot(point));
            if (point instanceof City) {
                addCityLabel(point);
            }
        }
        addCityLabel(path.get(0).getSource());
        addCityLabel(path.get(path.size() - 1).getDestination());
    }

    private void addCityLabel(PointOfInterest city) {
        Text label = new Text(city.getName());
        label.getStyleClass().add("route-city-label");
        label.setMouseTransparent(true);
        label.setY(16);
        //Centered under the point, so that it isn't cut at the edge of the map
        label.translateXProperty().bind(Bindings.createDoubleBinding(() -> -label.getLayoutBounds().getWidth() / 2, label.layoutBoundsProperty()));
        addMarker(city, label);
    }

    private void addMarker(PointOfInterest point, Node content) {
        double[] coordinates = Physics.convertToSvg(point.getX(), point.getY());
        Group marker = new Group(content);
        marker.setTranslateX(coordinates[0]);
        marker.setTranslateY(coordinates[1]);
        marker.getTransforms().add(markerScale);
        this.getChildren().add(marker);
    }

    private Polyline createPolyline(List<PointOfInterest> points, Color color, double widthInPixels) {
        Polyline line = new Polyline();
        for (PointOfInterest point : points) {
            double[] coordinates = Physics.convertToSvg(point.getX(), point.getY());
            line.getPoints().addAll(coordinates[0], coordinates[1]);
        }
        line.setFill(null);
        line.setStroke(color);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        line.setStrokeLineJoin(StrokeLineJoin.ROUND);
        line.strokeWidthProperty().bind(Bindings.multiply(widthInPixels, pixelSize));
        return line;
    }
}
