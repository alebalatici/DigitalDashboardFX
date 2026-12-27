package org.example.gui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.example.algorithms.Dijkstra;
import org.example.algorithms.PathResult;
import org.example.calculations.PointOfInterestService;
import org.example.calculations.VehicleService;
import org.example.core.City;
import org.example.core.Vehicle;
import org.example.gui.components.simulation_view_components.ControlsPanel;
import org.example.gui.components.simulation_view_components.RouteMapCanvas;
import org.example.gui.components.simulation_view_components.TelemetryPanel;
import org.example.gui.components.simulation_view_components.TerminalLogService;
import org.example.session.AppSessionNavigation;
import org.example.session.AppSessionTelemetryPreferences;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

import java.time.LocalDateTime;

public class SimulationView extends Pane {
    private final VehicleService srvVehicle;
    private final PointOfInterestService srvPointOfInterest;
    private final Runnable onHomePressed;
    private final Runnable onNavigationPressed;
    private final Runnable onSettingsPressed;

    private RouteMapCanvas mapCanvas;
    private TelemetryPanel telemetryPanel;

    private final javafx.animation.PauseTransition longDelay = new javafx.animation.PauseTransition(Duration.seconds(1));
    private final javafx.animation.PauseTransition shortDelay = new javafx.animation.PauseTransition(Duration.seconds(0.05));
    private TerminalLogService terminalLogService;

    private Vehicle activeVehicle;
    private City sourceCity;
    private City destinationCity;

    private LocalDateTime startDateTime;

    private final Initializer initializer = new Initializer();

    private VBox logContainer;
    private ScrollPane terminalScrollPane;

    private Button startStopSimulationButton;
    private Button restartSimulationButton;
    private Button refreshButton;

    private HBox simulationButtons;

    private Button buttonNavigation;

    public SimulationView(VehicleService srvVehicle, PointOfInterestService srvPointOfInterest, Runnable onHomePressed, Runnable onNavigationPressed, Runnable onSettingsPressed) {
        this.srvVehicle = srvVehicle;
        this.srvPointOfInterest = srvPointOfInterest;
        this.onHomePressed = onHomePressed;
        this.onNavigationPressed = onNavigationPressed;
        this.onSettingsPressed = onSettingsPressed;
        initializer.applyCSS("/style/simulation.css", this);
        initializeSimulationViewComponents();
    }

    private void initializeSimulationViewComponents() {
        BorderPane mainPane = new BorderPane();

        mainPane.prefWidthProperty().bind(this.widthProperty());
        mainPane.prefHeightProperty().bind(this.heightProperty());

        mainPane.getStyleClass().add("root");

        VBox mainContainer = new VBox(12);
        mainContainer.setPadding(new Insets(15, 25, 15, 25));

        activeVehicle = AppSessionNavigation.getInstance().getActiveVehicle();
        sourceCity = AppSessionNavigation.getInstance().getSourceCity();
        destinationCity = AppSessionNavigation.getInstance().getDestinationCity();
        startDateTime = AppSessionNavigation.getInstance().getStartDateTime();

        startStopSimulationButton = new Button("START SIMULATION");
        ColorUtils.updateSimulationButtonColor(startStopSimulationButton, activeVehicle.getEngineType());

        restartSimulationButton = new Button("RESTART SIMULATION");
        restartSimulationButton.setVisible(false);
        restartSimulationButton.setManaged(false);
        ColorUtils.updateSimulationButtonColor(restartSimulationButton, activeVehicle.getEngineType());

        simulationButtons = new HBox(10);
        simulationButtons.setAlignment(Pos.CENTER_LEFT);
        simulationButtons.getChildren().addAll(startStopSimulationButton, restartSimulationButton);

        HBox header = initializeHeader();
        GridPane simulationGrid = initializeSimulationGrid();

        VBox.setVgrow(simulationGrid, Priority.ALWAYS);

        mainContainer.getChildren().addAll(header, simulationGrid);

        mainPane.setCenter(mainContainer);
        this.getChildren().add(mainPane);

        computeRoute();

        this.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null) {
                mapCanvas.stopSimulation();
            }
        });
    }

    private HBox initializeHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setMinHeight(Region.USE_PREF_SIZE);

        Button homeButton = new Button("HOME");
        ColorUtils.updateCustomizeButtonColor(homeButton, activeVehicle.getEngineType());

        homeButton.setOnAction(e -> {
            if (onHomePressed != null) {
                onHomePressed.run();
            }
        });

        Label title = new Label("LIVE TRIP SIMULATION");
        title.getStyleClass().add("navigation-system-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox navigationBox = new VBox(8);
        navigationBox.setAlignment(Pos.TOP_RIGHT);

        String buttonText = "";
        if (sourceCity != null && destinationCity != null && startDateTime != null) {
            navigationBox.getChildren().add(initializeRouteChip());
            buttonText = "CHANGE ROUTE";
            simulationButtons.setVisible(true);
            simulationButtons.setManaged(true);
        }
        else {
            StringBuilder labelText = new StringBuilder();
            if (sourceCity == null) {
                labelText.append("The source city is missing.\n");
            }

            if (destinationCity == null) {
                labelText.append("The destination city is missing.\n");
            }

            if (startDateTime == null) {
                labelText.append("The start date & time are missing.\n");
            }
            Label missingLabel = new Label(labelText.toString().trim());
            missingLabel.getStyleClass().addAll("route-chip", "route-chip-text");
            navigationBox.getChildren().add(missingLabel);

            buttonText = "GO TO NAVIGATION SECTION";
            simulationButtons.setVisible(false);
            simulationButtons.setManaged(false);
        }

        buttonNavigation = new Button(buttonText);
        ColorUtils.updateCustomizeButtonColor(buttonNavigation, activeVehicle.getEngineType());

        buttonNavigation.setOnMouseClicked(e -> {
            if (onNavigationPressed != null) {
                onNavigationPressed.run();
            }
        });

        HBox titleBox = new HBox(15);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        titleBox.getChildren().addAll(homeButton, title);

        VBox titleAndButtonsBox = new VBox(8);
        titleAndButtonsBox.getChildren().addAll(titleBox, simulationButtons);

        header.getChildren().addAll(titleAndButtonsBox, spacer, navigationBox);
        return header;
    }

    /**
     * The route, the day with the time and the date, separated by thin lines
     */
    private HBox initializeRouteChip() {
        Label routeLabel = new Label("ROUTE: " + sourceCity.getName() + " → " + destinationCity.getName());
        ColorUtils.updateBadgeColor(routeLabel, activeVehicle.getEngineType(), "route-chip-name", initializer.getIngeritedClasses("route-chip-name"));

        Label timeLabel = new Label(startDateTime.getDayOfWeek() + " " + startDateTime.toLocalTime());
        timeLabel.getStyleClass().add("route-chip-text");
        timeLabel.setMinWidth(Region.USE_PREF_SIZE);

        Label dateLabel = new Label(startDateTime.toLocalDate().toString());
        dateLabel.getStyleClass().add("route-chip-date");
        dateLabel.setMinWidth(Region.USE_PREF_SIZE);

        HBox routeChip = new HBox(10);
        routeChip.setAlignment(Pos.CENTER);
        routeChip.setMaxWidth(Region.USE_PREF_SIZE);
        routeChip.getStyleClass().add("route-chip");
        routeChip.getChildren().addAll(routeLabel, initializeChipSeparator(), timeLabel, initializeChipSeparator(), dateLabel);
        return routeChip;
    }

    private Region initializeChipSeparator() {
        Region separator = new Region();
        separator.getStyleClass().add("route-chip-separator");
        return separator;
    }

    private GridPane initializeSimulationGrid() {
        GridPane simulationGrid = new GridPane();
        simulationGrid.setHgap(15);
        simulationGrid.setVgap(12);
        simulationGrid.setMinHeight(0);

        ColumnConstraints column1 = new ColumnConstraints();
        column1.setPercentWidth(60);
        ColumnConstraints column2 = new ColumnConstraints();
        column2.setPercentWidth(45);
        simulationGrid.getColumnConstraints().addAll(column1, column2);

        //The heights don't depend on the content: a message shown in a panel must not resize the map, because that restarts the simulation
        RowConstraints row1 = new RowConstraints(0, 380, Double.MAX_VALUE, Priority.ALWAYS, VPos.CENTER, true);
        RowConstraints row2 = new RowConstraints(290, 300, Double.MAX_VALUE, Priority.ALWAYS, VPos.CENTER, true);
        simulationGrid.getRowConstraints().addAll(row1, row2);

        VBox terminalPanel = initializeTerminalPanel();

        telemetryPanel = new TelemetryPanel(activeVehicle, initializer);
        VBox mapPanel = initializeMapPanel();

        VBox telemetryPanelBox = telemetryPanel.initializeTelemetryPanel();
        VBox controlsPanel = initializeControlsPanel();

        simulationGrid.add(mapPanel, 0, 0);
        simulationGrid.add(terminalPanel, 0, 1);
        simulationGrid.add(telemetryPanelBox, 1, 0);
        simulationGrid.add(controlsPanel, 1, 1);

        return simulationGrid;
    }

    private void computeRoute() {
        if (sourceCity != null && destinationCity != null && startDateTime != null && activeVehicle != null) {
            if (sourceCity.equals(destinationCity)) {
                mapCanvas.showWarningMessage("THE ORIGIN AND THE DESTINATION ARE THE SAME CITY", activeVehicle, initializer);
                setSimulationAvailable(false);
                return;
            }

            terminalLogService.log("INITIALIZING ROUTE CALCULATION", TerminalLogService.COLOR_DEFAULT);
            terminalLogService.log("ORIGIN: " + sourceCity.getStringSearching().toUpperCase(), TerminalLogService.COLOR_DEFAULT);
            terminalLogService.log("DESTINATION: " + destinationCity.getStringSearching().toUpperCase(), TerminalLogService.COLOR_DEFAULT);

            terminalLogService.log("ROUTING CRITERION: " + AppSessionTelemetryPreferences.getInstance().getRoutingCriterion().name().replace('_', ' '), TerminalLogService.COLOR_DEFAULT);

            terminalLogService.log("RUNNING DIJKSTRA...", TerminalLogService.COLOR_INFO);
            longDelay.play();

            PathResult pathResult = Dijkstra.dijkstra(
                    srvPointOfInterest.getGraph().getAdjacencyList(),
                    sourceCity,
                    destinationCity,
                    startDateTime,
                    activeVehicle
            );

            if (pathResult == null || pathResult.getPath() == null || pathResult.getPath().isEmpty()) {
                String warningMsg = "NO VALID ROUTE FOUND BETWEEN " + sourceCity.getName().toUpperCase() + " AND " + destinationCity.getName().toUpperCase();
                mapCanvas.showWarningMessage(warningMsg, "TIP: Increase the GRAPH CONECTIVITY RANGE from SIMULATION SETTINGS and click SAVE CHANGES", activeVehicle, initializer);
                terminalLogService.logCritical("ROUTE COMPUTATION FAILED", TerminalLogService.COLOR_ERROR);
                refreshButton.setVisible(true);
                refreshButton.setManaged(true);
                setSimulationAvailable(false);
            } else {
                refreshButton.setVisible(false);
                refreshButton.setManaged(false);
                setSimulationAvailable(true);
                mapCanvas.setRoute(pathResult);
                terminalLogService.log("OPTIMAL PATH FOUND", TerminalLogService.COLOR_INFO);
                shortDelay.play();
                terminalLogService.log("TOTAL POINTS VISITED: " + pathResult.getPointsOfInterest().size(), TerminalLogService.COLOR_INFO);
                terminalLogService.log(String.format("TOTAL DISTANCE: %.1f KM", pathResult.getTotalKm()), TerminalLogService.COLOR_INFO);
                long totalMinutes = Math.round(pathResult.getTotalHours() * 60);
                terminalLogService.log("TOTAL TIME (STOPS INCLUDED): " + totalMinutes / 60 + " H " + totalMinutes % 60 + " MIN", TerminalLogService.COLOR_INFO);
            }
        }

        else {
            mapCanvas.showWarningMessage("PLEASE SELECT THE JOURNEY PARAMETERS", activeVehicle, initializer);
        }

    }

    private void setSimulationAvailable(boolean available) {
        simulationButtons.setVisible(available);
        simulationButtons.setManaged(available);
    }

    private VBox initializeMapPanel() {
        VBox mapPanel = new VBox(8);
        mapPanel.getStyleClass().add("control-panel");
        mapPanel.setPadding(new Insets(12, 20, 12, 20));
        mapPanel.setMinHeight(0);

        Label title = new Label("GEOSPATIAL ROUTE MAP");
        title.getStyleClass().add("card-section-title");

        mapCanvas = new RouteMapCanvas(startStopSimulationButton, restartSimulationButton, terminalLogService, telemetryPanel);
        VBox.setVgrow(mapCanvas, Priority.ALWAYS);

        refreshButton = new Button("TRY AGAIN");
        ColorUtils.updateCustomizeButtonColor(refreshButton, activeVehicle.getEngineType());
        refreshButton.setVisible(false);
        refreshButton.setManaged(false);
        refreshButton.setOnAction(event -> {
            computeRoute();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        titleBox.getChildren().addAll(title, spacer, refreshButton, buttonNavigation);

        mapPanel.getChildren().addAll(titleBox, mapCanvas);
        return mapPanel;
    }

    private VBox initializeControlsPanel() {
        VBox controlsPanelBox = new VBox(8);
        controlsPanelBox.getStyleClass().add("control-panel");
        controlsPanelBox.setPadding(new Insets(12, 20, 12, 20));
        controlsPanelBox.setMinHeight(0);

        Label title = new Label("SIMULATION SETTINGS");
        title.getStyleClass().add("card-section-title");
        title.getStyleClass().add("card-section-title");

        ControlsPanel controlsPanel = new ControlsPanel(initializer, srvPointOfInterest, activeVehicle, onSettingsPressed, this::computeRoute);
        HBox vehicleSettingsBox = controlsPanel.initializeCarSettingsEditGroup();
        VBox routingBox = controlsPanel.initializeRoutingEditGroup();
        routingBox.setSpacing(6);

        controlsPanelBox.getChildren().addAll(title, vehicleSettingsBox, routingBox);
        return controlsPanelBox;
    }

    private VBox initializeTerminalPanel() {
        VBox terminalPanel = new VBox(8);
        terminalPanel.getStyleClass().add("control-panel");
        terminalPanel.setPadding(new Insets(12, 20, 12, 20));
        terminalPanel.setMinHeight(0);

        Label title = new Label("SYSTEM LOGS");
        title.getStyleClass().add("card-section-title");

        logContainer = new VBox(6);
        logContainer.setPadding(new Insets(10));
        logContainer.setStyle("-fx-background-color: #0A0B10;");

        terminalScrollPane = new ScrollPane(logContainer);
        terminalScrollPane.setFitToWidth(true);
        terminalScrollPane.setFitToHeight(true);
        terminalScrollPane.getStyleClass().add("custom-scroll-pane");

        terminalScrollPane.setMinHeight(0);
        terminalScrollPane.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(terminalScrollPane, Priority.ALWAYS);

        terminalLogService = new TerminalLogService(logContainer, terminalScrollPane);
        terminalLogService.log("SYSTEM LOGS INITIALIZED. READY.", TerminalLogService.COLOR_INFO);

        terminalPanel.getChildren().addAll(title, terminalScrollPane);
        return terminalPanel;
    }
}