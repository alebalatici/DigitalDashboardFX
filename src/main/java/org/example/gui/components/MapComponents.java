package org.example.gui.components;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.example.algorithms.RouteOptions;
import org.example.calculations.Physics;
import org.example.calculations.RoutingCriterion;
import org.example.core.City;
import org.example.core.PointOfInterest;
import org.example.gui.components.navigation_view_components.RoutePreviewLayer;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.List;
import java.util.function.Consumer;

public class MapComponents {
    private static final double MIN_ZOOM = 1.0;
    private static final double MAX_ZOOM = 150.0;
    //A short route is not enlarged more than this
    private static final double MAX_FIT_ZOOM = 60.0;

    //The space around the fitted points, in pixels. The pins are above their points, so the top needs more.
    private static final double FIT_MARGIN = 55.0;
    private static final double FIT_MARGIN_TOP = 75.0;

    private static final double CITY_PIN_SIZE = 1.0;

    private double startX;
    private double startY;

    private Pane root;
    private final Group mapGroup = new Group();
    private final Group pinLayer = new Group();
    private final Group journeyLayer = new Group();

    //The map is moved with these two; the pins and the lines keep the same size on the screen because of markerScale / pixelSize
    private final Translate translate = new Translate();
    private final Scale zoom = new Scale(1, 1);
    private final Scale markerScale = new Scale(1, 1);
    private final DoubleProperty pixelSize = new SimpleDoubleProperty(1);

    private final RoutePreviewLayer routeLayer = new RoutePreviewLayer(markerScale, pixelSize);

    private Node sourcePin;
    private Node destinationPin;

    //The height of the panels placed over the map: the fitted points must not be behind them
    private final DoubleProperty topOverlay = new SimpleDoubleProperty(0);
    private final DoubleProperty bottomOverlay = new SimpleDoubleProperty(0);

    //The area that must stay visible when the map is resized; null after the user moves the map
    private Bounds fittedArea;

    private final String mapPath;

    public MapComponents(String mapPath) {
        this.mapPath = mapPath;
    }

    /**
     * The map starts with Europe in the frame
     */
    public Pane initializeMapView() {
        mapGroup.getTransforms().setAll(translate, zoom);
        mapGroup.getChildren().setAll(loadCountries(), pinLayer, routeLayer, journeyLayer);

        root = new Pane(mapGroup);
        root.setMinSize(0, 0);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(root.widthProperty());
        clip.heightProperty().bind(root.heightProperty());
        root.setClip(clip);

        root.widthProperty().addListener((observable, oldValue, newValue) -> applyFit());
        root.heightProperty().addListener((observable, oldValue, newValue) -> applyFit());
        topOverlay.addListener((observable, oldValue, newValue) -> applyFit());
        bottomOverlay.addListener((observable, oldValue, newValue) -> applyFit());

        root.setOnScroll(event -> {
            if (event.getDeltaY() == 0) {
                return;
            }

            fittedArea = null;
            double zoomFactor = event.getDeltaY() < 0 ? 1 / 1.1 : 1.1;
            double newZoom = clamp(zoom.getX() * zoomFactor, MIN_ZOOM, MAX_ZOOM);
            double appliedFactor = newZoom / zoom.getX();

            //The point under the cursor stays in place
            setView(newZoom, event.getX() - (event.getX() - translate.getX()) * appliedFactor, event.getY() - (event.getY() - translate.getY()) * appliedFactor);
        });

        root.setOnMousePressed(event -> {
            startX = event.getSceneX() - translate.getX();
            startY = event.getSceneY() - translate.getY();
        });

        root.setOnMouseDragged(event -> {
            fittedArea = null;
            translate.setX(event.getSceneX() - startX);
            translate.setY(event.getSceneY() - startY);
        });

        double[] northWest = Physics.convertToSvg(61, -12);
        double[] southEast = Physics.convertToSvg(35, 34);
        fittedArea = new BoundingBox(northWest[0], northWest[1], southEast[0] - northWest[0], southEast[1] - northWest[1]);
        return root;
    }

    private Group loadCountries() {
        Group countries = new Group();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(mapPath)) {
            if (inputStream == null) {
                System.err.println("Failed to load SVG file");
                return countries;
            }

            DocumentBuilder dBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = dBuilder.parse(inputStream);
            doc.getDocumentElement().normalize();
            NodeList pathList = doc.getElementsByTagName("path");

            for (int i = 0; i < pathList.getLength(); i++) {
                String pathData = ((Element) pathList.item(i)).getAttribute("d");

                if (!pathData.isEmpty()) {
                    SVGPath svgPath = new SVGPath();
                    svgPath.setContent(pathData);

                    svgPath.setFill(Color.web("#FF0055"));
                    svgPath.setStroke(Color.BLACK);
                    //The borders don't get thick when a short route is enlarged
                    svgPath.strokeWidthProperty().bind(Bindings.min(0.05, pixelSize));

                    countries.getChildren().add(svgPath);
                }
            }

        } catch (Exception e) {
            System.err.println("Failed to load SVG file" + e.getMessage());
        }
        return countries;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void setView(double newZoom, double x, double y) {
        zoom.setX(newZoom);
        zoom.setY(newZoom);
        translate.setX(x);
        translate.setY(y);

        pixelSize.set(1 / newZoom);
        //On the whole world the pins get smaller, otherwise they would cover the continents
        double pinScale = Math.min(1, newZoom / 5) / newZoom;
        markerScale.setX(pinScale);
        markerScale.setY(pinScale);
    }

    /**
     * Moves the map so that all the points are visible, with a margin around them
     */
    public void fitToPoints(List<? extends PointOfInterest> points) {
        if (points.isEmpty()) {
            return;
        }

        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (PointOfInterest point : points) {
            double[] coordinates = Physics.convertToSvg(point.getX(), point.getY());
            minX = Math.min(minX, coordinates[0]);
            maxX = Math.max(maxX, coordinates[0]);
            minY = Math.min(minY, coordinates[1]);
            maxY = Math.max(maxY, coordinates[1]);
        }

        fittedArea = new BoundingBox(minX, minY, maxX - minX, maxY - minY);
        applyFit();
    }

    public void setTopOverlay(Region panel) {
        topOverlay.bind(panel.heightProperty());
    }

    public void setBottomOverlay(Region panel) {
        bottomOverlay.bind(panel.heightProperty());
    }

    private void applyFit() {
        double marginTop = topOverlay.get() + FIT_MARGIN_TOP;
        double usableWidth = root.getWidth() - 2 * FIT_MARGIN;
        double usableHeight = root.getHeight() - marginTop - bottomOverlay.get() - FIT_MARGIN;
        if (fittedArea == null || usableWidth <= 0 || usableHeight <= 0) {
            return;
        }

        //Two equal points have no width or height: the division gives infinity, limited by the maximum zoom
        double newZoom = clamp(Math.min(usableWidth / fittedArea.getWidth(), usableHeight / fittedArea.getHeight()), MIN_ZOOM, MAX_FIT_ZOOM);
        setView(newZoom, FIT_MARGIN + usableWidth / 2 - fittedArea.getCenterX() * newZoom, marginTop + usableHeight / 2 - fittedArea.getCenterY() * newZoom);
    }

    private Node placePin(Group layer, PointOfInterest pointOfInterest, double size) {
        double[] coordinates = Physics.convertToSvg(pointOfInterest.getX(), pointOfInterest.getY());
        Group pin = new Group(MapMarkers.createPin(pointOfInterest, size));
        pin.setTranslateX(coordinates[0]);
        pin.setTranslateY(coordinates[1]);
        pin.getTransforms().add(markerScale);
        layer.getChildren().add(pin);
        return pin;
    }

    public void addPin(PointOfInterest pointOfInterest, double size) {
        placePin(pinLayer, pointOfInterest, size);
    }

    public void clearActivePins() {
        pinLayer.getChildren().clear();
    }

    /**
     * @param city The origin of the journey, or null to remove its pin
     */
    public void setSourceCity(City city) {
        journeyLayer.getChildren().remove(sourcePin);
        sourcePin = city == null ? null : placePin(journeyLayer, city, CITY_PIN_SIZE);
    }

    /**
     * @param city The destination of the journey, or null to remove its pin
     */
    public void setDestinationCity(City city) {
        journeyLayer.getChildren().remove(destinationPin);
        destinationPin = city == null ? null : placePin(journeyLayer, city, CITY_PIN_SIZE);
    }

    public void showRoutes(RouteOptions options, RoutingCriterion selected, Consumer<RoutingCriterion> onRouteClicked) {
        routeLayer.showRoutes(options, selected, onRouteClicked);
    }

    public void clearRoutes() {
        routeLayer.getChildren().clear();
    }
}
