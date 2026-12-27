package org.example.gui.components;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;
import javafx.util.Duration;
import org.example.core.City;
import org.example.core.GasStation;
import org.example.core.Hotel;
import org.example.core.PointOfInterest;
import org.example.core.Restaurant;

import java.util.Map;

/**
 * Vector markers for the SVG map. The tip of each pin is at (0, 0) and the sizes are in screen pixels.
 */
public class MapMarkers {
    private static final String PIN_SHAPE = "M0 0 C-2.5 -5.5 -11 -11.5 -11 -20 A11 11 0 1 1 11 -20 C11 -11.5 2.5 -5.5 0 0 Z";
    private static final double PIN_CENTER_Y = -20;

    private static final Color PIN_FILL = Color.web("#14060D");
    private static final Color CITY_COLOR = Color.web("#FFC2D6");
    private static final Color GAS_STATION_COLOR = Color.web("#7DE8A8");
    private static final Color HOTEL_COLOR = Color.web("#C9AEFF");
    private static final Color RESTAURANT_COLOR = Color.web("#FFD67A");

    //All the icons are drawn with lines, in a 24 x 24 box
    private static final double ICON_BOX = 24;
    private static final String GAS_STATION_ICON = "M5 21 V5 A2 2 0 0 1 7 3 H13 A2 2 0 0 1 15 5 V21 M3 21 H17 M8 7 H12 V11 H8 Z M15 13 H16.5 A1.5 1.5 0 0 1 18 14.5 V17 A1.5 1.5 0 0 0 21 17 V9 L18 6";
    private static final String HOTEL_ICON = "M3 19 V6 M3 16 H21 V19 M21 16 V13 A3 3 0 0 0 18 10 H11 V16 M7 13 A2 2 0 1 0 7 9 A2 2 0 1 0 7 13";
    private static final String RESTAURANT_ICON = "M7 3 V21 M4 3 V8 A3 3 0 0 0 10 8 V3 M17 21 V3 C14.5 4.5 13.5 8 13.5 13 H17";

    private static final Map<String, String> CITY_ICONS = Map.ofEntries(
            //Eiffel Tower
            Map.entry("Paris", "M12 1.5 V5 M12 5 C11.5 12 9 17.5 5 22 M12 5 C12.5 12 15 17.5 19 22 M10 13 H14 M8 17 H16 M9 22 C9 18.5 15 18.5 15 22"),
            //Big Ben
            Map.entry("London", "M12 1 L15.5 6.5 H8.5 Z M8.5 6.5 V22 M15.5 6.5 V22 M6.5 22 H17.5 M8.5 14 H15.5 M12 8 A2.2 2.2 0 1 0 12 12.4 A2.2 2.2 0 1 0 12 8 M12 16.5 V22"),
            //Colosseum
            Map.entry("Rome", "M3 20 V9.5 C3 7 7 5 11.5 5 C15 5 17 6 17 8.5 L21 11 V20 Z M3 12.5 H21 M6 20 V17 A1.5 1.5 0 0 1 9 17 V20 M10.5 20 V17 A1.5 1.5 0 0 1 13.5 17 V20 M15 20 V17 A1.5 1.5 0 0 1 18 17 V20"),
            //Parthenon
            Map.entry("Athens", "M3 9 L12 3.5 L21 9 Z M4.5 11.5 H19.5 M6 11.5 V18.5 M10 11.5 V18.5 M14 11.5 V18.5 M18 11.5 V18.5 M4.5 18.5 H19.5 M3 21 H21"),
            //Brandenburg Gate
            Map.entry("Berlin", "M3 8.5 H21 V11.5 H3 Z M4.5 11.5 V21 M9 11.5 V21 M15 11.5 V21 M19.5 11.5 V21 M2.5 21 H21.5 M8.5 8.5 V6 H15.5 V8.5 M10 6 V4 M12 6 V2.5 M14 6 V4"),
            //Canal house
            Map.entry("Amsterdam", "M6 22 V9.5 H8 V6.5 H10 V3.5 H14 V6.5 H16 V9.5 H18 V22 Z M10 22 V17.5 H14 V22 M9 12 V14.5 M12 12 V14.5 M15 12 V14.5 M12 6.5 V8.5"),
            //Hagia Sophia
            Map.entry("Istanbul", "M6.5 21 V15 C6.5 11 9 9 12 7 C15 9 17.5 11 17.5 15 V21 M12 7 V4 M6.5 15 H17.5 M2.5 21 V8 L3.5 4 L4.5 8 V21 M19.5 21 V8 L20.5 4 L21.5 8 V21 M10 21 V18.5 A2 2 0 0 1 14 18.5 V21 M1.5 21 H22.5"),
            //Sagrada Familia
            Map.entry("Barcelona", "M3 21 V12 L4.75 6.5 L6.5 12 V21 M7.5 21 V8.5 L9.5 2 L11.5 8.5 V21 M12.5 21 V8.5 L14.5 2 L16.5 8.5 V21 M17.5 21 V12 L19.25 6.5 L21 12 V21 M2 21 H22"),
            //Arch of Triumph
            Map.entry("Bucharest", "M4 21 V6.5 H20 V21 M2.5 6.5 H21.5 M5.5 6.5 V3.5 H18.5 V6.5 M8.5 21 V14.5 A3.5 3.5 0 0 1 15.5 14.5 V21 M2.5 21 H8.5 M15.5 21 H21.5"),
            //St. Michael's Church
            Map.entry("Cluj-Napoca", "M9 21 V9 L12 1.5 L15 9 V21 M9 9 H15 M3.5 21 V14.5 L9 11 M20.5 21 V14.5 L15 11 M2 21 H22 M10.5 21 V18 L12 16 L13.5 18 V21 M12 11 V13.5"),
            //Empire State Building
            Map.entry("New York", "M12 1 V5 M10 8.5 V5 H14 V8.5 M8 12.5 V8.5 H16 V12.5 M6 22 V12.5 H18 V22 M4 22 H20 M10 12.5 V22 M14 12.5 V22"),
            //Torii gate
            Map.entry("Tokyo", "M2.5 4.5 C8 6.5 16 6.5 21.5 4.5 M4 10 H20 M7 6 V21 M17 6 V21 M12 6 V10"),
            //Opera House
            Map.entry("Sydney", "M2 20 H22 M3.5 20 C3.5 14 6.5 10 10.5 8 C9.5 12 9.5 16 10 20 M10 20 C10 12 12.5 7 17 4 C16 10 16 15 16.5 20 M16.5 20 C16.5 16 18 13 20.5 11.5 C20 14.5 20 17 20.5 20")
    );

    public static boolean hasLandmark(PointOfInterest pointOfInterest) {
        return pointOfInterest instanceof City && CITY_ICONS.containsKey(pointOfInterest.getName());
    }

    /**
     * @param size The size of a simple pin (1 = 22 x 31 pixels). The cities with a landmark are larger, so that the drawing is readable.
     */
    public static Node createPin(PointOfInterest pointOfInterest, double size) {
        Color color = getColor(pointOfInterest);

        SVGPath pin = new SVGPath();
        pin.setContent(PIN_SHAPE);
        pin.setFill(PIN_FILL);
        pin.setStroke(color);
        pin.setStrokeWidth(1.3);

        Group marker = new Group(pin);
        String icon = getIcon(pointOfInterest);
        if (icon != null) {
            marker.getChildren().add(createIcon(icon, color, hasLandmark(pointOfInterest) ? 15.5 : 12.5));
        }
        else {
            Circle ring = new Circle(0, PIN_CENTER_Y, 4.5, Color.web("#FF0055"));
            ring.setStroke(color);
            ring.setStrokeWidth(1.3);
            marker.getChildren().add(ring);
        }

        double scale = hasLandmark(pointOfInterest) ? size * 1.55 : size;
        marker.getTransforms().add(new Scale(scale, scale));
        installTooltip(marker, pointOfInterest);
        return marker;
    }

    /**
     * A small marker for a location that the route passes without stopping
     */
    public static Node createDot(PointOfInterest pointOfInterest) {
        Circle dot = new Circle(pointOfInterest instanceof City ? 5 : 3.5, PIN_FILL);
        dot.setStroke(getColor(pointOfInterest));
        dot.setStrokeWidth(1.5);
        installTooltip(dot, pointOfInterest);
        return dot;
    }

    private static SVGPath createIcon(String content, Color color, double iconSize) {
        double scale = iconSize / ICON_BOX;

        SVGPath icon = new SVGPath();
        icon.setContent(content);
        icon.setFill(null);
        icon.setStroke(color);
        icon.setStrokeWidth(1.5);
        icon.setStrokeLineCap(StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(StrokeLineJoin.ROUND);
        icon.setMouseTransparent(true);
        icon.getTransforms().add(new Scale(scale, scale));
        icon.setTranslateX(-iconSize / 2);
        icon.setTranslateY(PIN_CENTER_Y - iconSize / 2);
        return icon;
    }

    private static String getIcon(PointOfInterest pointOfInterest) {
        if (pointOfInterest instanceof GasStation) {
            return GAS_STATION_ICON;
        }

        if (pointOfInterest instanceof Hotel) {
            return HOTEL_ICON;
        }

        if (pointOfInterest instanceof Restaurant) {
            return RESTAURANT_ICON;
        }
        return hasLandmark(pointOfInterest) ? CITY_ICONS.get(pointOfInterest.getName()) : null;
    }

    private static Color getColor(PointOfInterest pointOfInterest) {
        if (pointOfInterest instanceof GasStation) {
            return GAS_STATION_COLOR;
        }

        if (pointOfInterest instanceof Hotel) {
            return HOTEL_COLOR;
        }

        if (pointOfInterest instanceof Restaurant) {
            return RESTAURANT_COLOR;
        }
        return CITY_COLOR;
    }

    private static void installTooltip(Node marker, PointOfInterest pointOfInterest) {
        Tooltip tooltip = new Tooltip(pointOfInterest.getName());
        tooltip.setShowDelay(Duration.millis(100));
        tooltip.getStyleClass().add("navigation-tooltip");
        Tooltip.install(marker, tooltip);
    }
}
