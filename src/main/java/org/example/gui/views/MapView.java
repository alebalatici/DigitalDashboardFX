package org.example.gui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import org.example.calculations.PointOfInterestService;
import org.example.core.PointOfInterest;
import org.example.core.Vehicle;
import org.example.gui.components.MapComponents;
import org.example.gui.utils.ColorUtils;
import org.example.session.AppSessionNavigation;

import java.util.List;

public class MapView extends BorderPane {
    private static final double PIN_SIZE = 1.0;
    private static final double SHOW_ALL_PIN_SIZE = 0.7;

    private final PointOfInterestService srvPointOfInterest;
    private final Runnable onHomePressed;

    private MapComponents mapComponent;

    public MapView(PointOfInterestService srvPointOfInterest, Runnable onHomePressed) {
        this.srvPointOfInterest = srvPointOfInterest;
        this.onHomePressed = onHomePressed;
        initializeMapViewComponents();
    }

    private void initializeMapViewComponents() {
        this.getStyleClass().add("root");
        mapComponent = new MapComponents("map/world.svg");

        Pane mapPane = mapComponent.initializeMapView();
        HBox header = initializeHeader();
        HBox filterBar = initializeFilterBar();
        mapComponent.setTopOverlay(header);
        mapComponent.setBottomOverlay(filterBar);

        //The header and the filters are over the map, which fills the whole screen
        StackPane.setAlignment(header, Pos.TOP_CENTER);
        StackPane.setAlignment(filterBar, Pos.BOTTOM_CENTER);
        this.setCenter(new StackPane(mapPane, header, filterBar));
    }

    private HBox initializeHeader() {
        Button homeButton = new Button("HOME");
        Vehicle activeVehicle = AppSessionNavigation.getInstance().getActiveVehicle();
        homeButton.getStyleClass().add("map-home-button");
        ColorUtils.updateCustomizeButtonColor(homeButton, activeVehicle.getEngineType());
        homeButton.setOnAction(e -> {
            if (onHomePressed != null) {
                onHomePressed.run();
            }
        });

        Label title = new Label("MAP");
        title.getStyleClass().add("navigation-system-title");

        HBox header = new HBox(15, homeButton, title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(25, 25, 15, 25));
        header.setMaxHeight(Region.USE_PREF_SIZE);
        header.getStyleClass().add("map-overlay-panel");
        return header;
    }

    private HBox initializeFilterBar() {
        HBox filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER);
        filterBar.setPadding(new Insets(15, 10, 25, 10));
        filterBar.setMaxHeight(Region.USE_PREF_SIZE);
        filterBar.getStyleClass().add("map-overlay-panel");

        filterBar.getChildren().addAll(
                createFilterButton("CITIES", () -> showPins(srvPointOfInterest.getOnlyCities(), PIN_SIZE)),
                createFilterButton("GAS STATIONS", () -> showPins(srvPointOfInterest.getOnlyGasStations(), PIN_SIZE)),
                createFilterButton("HOTELS", () -> showPins(srvPointOfInterest.getOnlyHotels(), PIN_SIZE)),
                createFilterButton("RESTAURANTS", () -> showPins(srvPointOfInterest.getOnlyRestaurants(), PIN_SIZE)),
                createFilterButton("SHOW ALL", this::showAllPins)
        );
        return filterBar;
    }

    private Button createFilterButton(String text, Runnable showPins) {
        Button filterButton = new Button(text);
        filterButton.getStyleClass().add("map-filter-button");
        filterButton.setOnAction(e -> {
            mapComponent.clearActivePins();
            showPins.run();
        });
        return filterButton;
    }

    private void showAllPins() {
        showPins(srvPointOfInterest.getOnlyGasStations(), SHOW_ALL_PIN_SIZE);
        showPins(srvPointOfInterest.getOnlyHotels(), SHOW_ALL_PIN_SIZE);
        showPins(srvPointOfInterest.getOnlyRestaurants(), SHOW_ALL_PIN_SIZE);
        //The cities are the last, so that they are above the other pins
        showPins(srvPointOfInterest.getOnlyCities(), SHOW_ALL_PIN_SIZE);
    }

    private void showPins(List<? extends PointOfInterest> points, double size) {
        for (PointOfInterest point : points) {
            mapComponent.addPin(point, size);
        }
    }
}
