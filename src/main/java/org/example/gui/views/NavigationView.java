package org.example.gui.views;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.algorithms.RouteOptions;
import org.example.calculations.PointOfInterestService;
import org.example.calculations.RoutingCriterion;
import org.example.calculations.VehicleService;
import org.example.core.City;
import org.example.core.PointOfInterest;
import org.example.core.Vehicle;
import org.example.gui.components.MapComponents;
import org.example.gui.components.navigation_view_components.RoutesPanel;
import org.example.gui.components.simulation_view_components.ControlsPanel;
import org.example.session.AppSessionNavigation;
import org.example.session.AppSessionTelemetryPreferences;
import org.example.gui.utils.AutoCompleteHelper;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class NavigationView extends BorderPane {
    private static final double PANEL_WIDTH = 380;

    private final VehicleService srvVehicle;
    private final PointOfInterestService srvPointOfInterest;
    private Initializer initializer = new Initializer();
    private final Runnable onHomePressed;

    private TextField startLocationInput;
    private TextField destinationLocationInput;
    Vehicle activeVehicle;

    private City sourceCity;
    private City destinationCity;

    private MapComponents mapComponent;
    private ControlsPanel controlsPanel;
    private RoutesPanel routesPanel;

    //The result of the last search, or null if the journey was changed since then
    private RouteOptions routeOptions;
    //The last criterion picked by the user. A search can activate another one if this one has no route.
    private RoutingCriterion preferredCriterion;

    public NavigationView(VehicleService srvVehicle, PointOfInterestService srvPointOfInterest, Runnable onHomePressed) {
        this.srvVehicle = srvVehicle;
        this.srvPointOfInterest = srvPointOfInterest;
        this.onHomePressed = onHomePressed;
        initializer.applyCSS("/style/navigation.css", this);
        initializeNavigationViewComponents();
    }

    private void initializeNavigationViewComponents() {
        this.getStyleClass().add("root");

        activeVehicle = AppSessionNavigation.getInstance().getActiveVehicle();
        preferredCriterion = AppSessionTelemetryPreferences.getInstance().getRoutingCriterion();

        mapComponent = new MapComponents("map/world.svg");
        Pane mapPane = mapComponent.initializeMapView();

        routesPanel = new RoutesPanel(this::selectCriterion);
        mapComponent.setBottomOverlay(routesPanel);
        StackPane.setAlignment(routesPanel, Pos.BOTTOM_CENTER);
        clearRoutes();

        this.setLeft(initializeControlPanel());
        this.setCenter(new StackPane(mapPane, routesPanel));
    }

    /**
     * The header is always visible; everything under it scrolls on a small window
     */
    private VBox initializeControlPanel() {
        Button searchButton = new Button("SEARCH ROUTES");
        searchButton.setMaxWidth(Double.MAX_VALUE);
        searchButton.setMinHeight(45);
        ColorUtils.updateCustomizeButtonColor(searchButton, activeVehicle.getEngineType());
        searchButton.setOnAction(e -> searchRoutes());

        VBox inputs = new VBox(20);
        inputs.setPadding(new Insets(0, 12, 0, 0));
        inputs.getChildren().addAll(initializeSearchRoutePanel(), initializeDateTimePicker(), searchButton, initializeSimulationSettings());

        ScrollPane scrollPane = new ScrollPane(inputs);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setMinHeight(0);
        scrollPane.getStyleClass().add("custom-scroll-pane");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox controlPanel = new VBox(20);
        controlPanel.setPadding(new Insets(25));
        controlPanel.setPrefWidth(PANEL_WIDTH);
        controlPanel.setMinWidth(PANEL_WIDTH);
        controlPanel.getChildren().addAll(initializeHeader(), scrollPane);
        return controlPanel;
    }

    private VBox initializeSimulationSettings() {
        Label title = new Label("SIMULATION SETTINGS");
        title.getStyleClass().add("input-label-text");

        controlsPanel = new ControlsPanel(initializer, srvPointOfInterest, activeVehicle, this::onConnectivityChanged, this::selectCriterion);
        VBox routingBox = controlsPanel.initializeRoutingEditGroup();
        routingBox.setSpacing(6);

        VBox settings = new VBox(12);
        settings.getChildren().addAll(title, routingBox);
        return settings;
    }

    /**
     * Finds a route for each criterion and shows them on the map
     */
    private void searchRoutes() {
        clearRoutes();
        LocalDateTime startDateTime = AppSessionNavigation.getInstance().getStartDateTime();

        List<String> missing = new ArrayList<>();
        if (sourceCity == null) { missing.add("ORIGIN POINT"); }
        if (destinationCity == null) { missing.add("DESTINATION"); }
        if (AppSessionNavigation.getInstance().getStartDate() == null) { missing.add("START DATE"); }
        if (AppSessionNavigation.getInstance().getStartTime() == null) { missing.add("START TIME"); }

        if (!missing.isEmpty()) {
            routesPanel.showMessage("MISSING OR INVALID:\n" + String.join(", ", missing), true);
            return;
        }

        if (sourceCity.equals(destinationCity)) {
            routesPanel.showMessage("THE ORIGIN AND THE DESTINATION ARE THE SAME CITY", true);
            return;
        }

        routeOptions = RouteOptions.compute(srvPointOfInterest.getGraph().getAdjacencyList(), sourceCity, destinationCity, startDateTime, activeVehicle);

        RoutingCriterion selected = routeOptions.getDefaultCriterion(preferredCriterion);
        if (selected == null) {
            setActiveCriterion(preferredCriterion);
            routesPanel.showRoutes(routeOptions, null, "NO ROUTE FOUND BETWEEN " + sourceCity.getName().toUpperCase() + " AND " + destinationCity.getName().toUpperCase()
                    + "\nIncrease the GRAPH CONNECTIVITY DISTANCE and press SAVE CHANGES, or check the vehicle and trip values from SETTINGS.", true);
            return;
        }
        showRoute(selected);
    }

    /**
     * The user picked a criterion from the settings, a card or directly a route on the map
     */
    private void selectCriterion(RoutingCriterion criterion) {
        if (routeOptions != null && !routeOptions.isEmpty()) {
            if (!routeOptions.hasRoute(criterion)) {
                //The previous route stays active, so the settings must show its criterion again
                Platform.runLater(controlsPanel::showActiveCriterion);
                return;
            }
            preferredCriterion = criterion;
            showRoute(criterion);
            return;
        }

        preferredCriterion = criterion;
        setActiveCriterion(criterion);
    }

    private void showRoute(RoutingCriterion criterion) {
        setActiveCriterion(criterion);
        mapComponent.showRoutes(routeOptions, criterion, this::selectCriterion);
        routesPanel.showRoutes(routeOptions, criterion, getRoutesMessage(), hasUnavailableRoute());

        //All the routes stay in the frame, so that each one can be clicked
        List<PointOfInterest> points = new ArrayList<>();
        for (RoutingCriterion option : RouteOptions.CRITERIA) {
            if (routeOptions.hasRoute(option)) {
                points.addAll(routeOptions.getRoute(option).getPointsOfInterest());
            }
        }
        mapComponent.fitToPoints(points);
    }

    private boolean hasUnavailableRoute() {
        return RouteOptions.CRITERIA.stream().anyMatch(criterion -> !routeOptions.hasRoute(criterion));
    }

    private String getRoutesMessage() {
        List<String> notes = new ArrayList<>();
        for (RoutingCriterion criterion : RouteOptions.CRITERIA) {
            RoutingCriterion sameAs = routeOptions.getSameAs(criterion);
            if (!routeOptions.hasRoute(criterion)) {
                notes.add("NO ROUTE FOR " + RoutesPanel.getCriterionName(criterion));
            }
            else if (sameAs != null) {
                notes.add(RoutesPanel.getCriterionName(criterion) + " IS THE SAME AS " + RoutesPanel.getCriterionName(sameAs));
            }
        }
        return notes.isEmpty() ? "SELECT A ROUTE FROM THE CARDS OR FROM THE MAP" : String.join("\n", notes);
    }

    private void setActiveCriterion(RoutingCriterion criterion) {
        AppSessionTelemetryPreferences.getInstance().setRoutingCriterion(criterion);
        controlsPanel.showActiveCriterion();
    }

    /**
     * The displayed routes are no longer valid after a change of the journey
     */
    private void clearRoutes() {
        routeOptions = null;
        mapComponent.clearRoutes();
        routesPanel.showMessage("CHOOSE THE JOURNEY, THEN PRESS SEARCH ROUTES", false);
    }

    private void onConnectivityChanged() {
        if (routeOptions != null) {
            searchRoutes();
        }
    }

    private void onCitiesChanged() {
        mapComponent.setSourceCity(sourceCity);
        mapComponent.setDestinationCity(destinationCity);
        clearRoutes();

        if (sourceCity != null && destinationCity != null) {
            mapComponent.fitToPoints(List.of(sourceCity, destinationCity));
        }
    }

    private HBox initializeHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(15);

        Button homeButton = new Button("HOME");
        homeButton.setMinWidth(Region.USE_PREF_SIZE);
        ColorUtils.updateCustomizeButtonColor(homeButton, activeVehicle.getEngineType());
        homeButton.setOnAction(e -> {
            if (onHomePressed != null) {
                onHomePressed.run();
            }
        });

        Label title = new Label("NAVIGATION SYSTEM");
        title.getStyleClass().add("navigation-system-title");

        header.getChildren().addAll(homeButton, title);
        return header;
    }

    private VBox initializeDateTimePicker() {
        VBox dateTimePicker = new VBox();
        dateTimePicker.setSpacing(10);

        Label dateLabel = new Label("START DATE");
        dateLabel.getStyleClass().add("input-label-text");

        DatePicker datePicker = new DatePicker();
       // datePicker.setValue(LocalDate.now());
        datePicker.getStyleClass().add("custom-date-picker");
        TextField timeField = new TextField();

        LocalDate startDate = AppSessionNavigation.getInstance().getStartDate();
        if (startDate != null) {
            datePicker.setValue(startDate);
        }

        LocalTime startTime = AppSessionNavigation.getInstance().getStartTime();
        if (startTime != null) {
            timeField.setText(startTime.toString());
        }

        datePicker.setOnAction(selectedDace -> {
            AppSessionNavigation.getInstance().setStartDate(datePicker.getValue());
            clearRoutes();
        });

        timeField.textProperty().addListener((observable, oldValue, newValue) -> {
            AppSessionNavigation.getInstance().setStartTime(parseTime(newValue));
            clearRoutes();
        });

        AutoCompleteHelper.setupAutoCompleteTime(timeField, selectedTime -> {
            timeField.setText(selectedTime.toString());
            AppSessionNavigation.getInstance().setStartTime(selectedTime);
        });

        VBox timeBox = initializer.initializeInputGroup(timeField, "START TIME", "ex: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));

        dateTimePicker.getChildren().addAll(dateLabel, datePicker, timeBox);
        return dateTimePicker;
    }

    private LocalTime parseTime(String text) {
        try {
            return LocalTime.parse(text.trim(), DateTimeFormatter.ofPattern("H:mm"));
        }

        catch (DateTimeParseException e) {
            return null;
        }
    }

    private City findCityByText(String text) {
        return srvPointOfInterest.getOnlyCities().stream().filter(city -> city.getStringSearching().equalsIgnoreCase(text.trim())).findFirst().orElse(null);
    }

    private void setSourceCity(City city) {
        this.sourceCity = city;
        AppSessionNavigation.getInstance().setSourceCity(city);
        onCitiesChanged();
    }

    private void setDestinationCity(City city) {
        this.destinationCity = city;
        AppSessionNavigation.getInstance().setDestinationCity(city);
        onCitiesChanged();
    }

    private VBox initializeSearchRoutePanel() {
        VBox searchRoutePanel = new VBox();
        searchRoutePanel.setSpacing(10);

        startLocationInput = new TextField();
        destinationLocationInput = new TextField();

        this.sourceCity = AppSessionNavigation.getInstance().getSourceCity();
        this.destinationCity = AppSessionNavigation.getInstance().getDestinationCity();

        if (sourceCity != null) {
            startLocationInput.setText(sourceCity.getStringSearching());
        }

        if (destinationCity != null) {
            destinationLocationInput.setText(destinationCity.getStringSearching());
        }
        onCitiesChanged();

        //The selected city must always match the text, otherwise the simulation would use the previous selection
        startLocationInput.textProperty().addListener((observable, oldValue, newValue) -> setSourceCity(findCityByText(newValue)));
        destinationLocationInput.textProperty().addListener((observable, oldValue, newValue) -> setDestinationCity(findCityByText(newValue)));

        AutoCompleteHelper.setupAutoCompleteCity(startLocationInput, srvPointOfInterest, this::setSourceCity);
        AutoCompleteHelper.setupAutoCompleteCity(destinationLocationInput, srvPointOfInterest, this::setDestinationCity);

        VBox startBox = initializer.initializeInputGroup(startLocationInput, "ORIGIN POINT", "ex: Cluj-Napoca, Romania");
        VBox destBox = initializer.initializeInputGroup(destinationLocationInput, "DESTINATION", "ex: Paris, France");

        searchRoutePanel.getChildren().addAll(startBox, destBox);
        return searchRoutePanel;
    }
}