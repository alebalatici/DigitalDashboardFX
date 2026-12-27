package org.example.gui.views;

import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;
import org.example.calculations.CalculationsService;
import org.example.calculations.Physics;
import org.example.calculations.PointOfInterestService;
import org.example.calculations.VehicleService;
import org.example.core.City;
import org.example.core.Vehicle;
import org.example.gui.components.MapComponents;
import org.example.gui.components.settings_view_components.GeneralVehicleInformationForm;
import org.example.session.AppSessionNavigation;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class DashboardView extends BorderPane {
    //The size of the pictures behind the cards; each card scales its picture to cover it
    private static final double BACKGROUND_WIDTH = 640;
    private static final double BACKGROUND_HEIGHT = 480;
    private static final double MAP_BLUR = 8;
    private static final double DRAWING_BLUR = 5;
    //The map is a bright filled shape, so it is dimmed more than the drawings with lines
    private static final ColorAdjust MAP_DIMMING = new ColorAdjust(0, -0.3, -0.45, 0);
    private static final double CARD_RADIUS = 8;
    private static final int NEARBY_CITIES = 5;

    //Drawing the map takes a while, so its pictures are kept and only a new journey changes the navigation one
    private static Image mapBackground;
    private static Image navigationBackground;
    private static List<City> navigationBackgroundJourney;


    private final VehicleService srvVehicle;
    private final PointOfInterestService srvPointOfInterest;
    private final Initializer initializer = new Initializer();

    private Vehicle activeVehicle;

    private City sourceCity;
    private City destinationCity;

    public DashboardView(VehicleService srvVehicle, PointOfInterestService srvPointOfInterest) {
        this.srvVehicle = srvVehicle;
        this.srvPointOfInterest = srvPointOfInterest;
        initializer.applyCSS("/style/dashboard_menu.css", this);
        initializeDashboardViewComponents();
    }

    private void initializeDashboardViewComponents() {
        this.getStyleClass().add("root");
        this.setTop(initializeTopHeader());
        this.setCenter(initializeMainDashboardLayout());
        this.setBottom(initializeFooter());
    }

    private HBox initializeTopHeader() {
        HBox header = new HBox();
        header.getStyleClass().add("hud-header-container");
        header.setAlignment(Pos.CENTER_LEFT);

        Label systemTitle = new Label("SYSTEM CONTROL CENTER");
        systemTitle.getStyleClass().add("system-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox dateTimeBox = new VBox(2);
        dateTimeBox.setAlignment(Pos.CENTER_RIGHT);

        Label timeLabel = new Label("00:00:00");
        timeLabel.getStyleClass().add("time-label");

        HBox statusLine = new HBox(10);
        statusLine.setAlignment(Pos.CENTER_RIGHT);

        Label statusDot = new Label("ONLINE");
        statusDot.getStyleClass().add("system-status-indicator");

        Label dateLabel = new Label("SYSTEM READY");
        dateLabel.getStyleClass().add("date-label");

        statusLine.getChildren().addAll(statusDot, dateLabel);
        dateTimeBox.getChildren().addAll(timeLabel, statusLine);

        initializer.initializeDateTimeLabels(timeLabel, dateLabel);
        header.getChildren().addAll(systemTitle, spacer, dateTimeBox);
        return header;
    }

    private GridPane initializeMainDashboardLayout() {
        GridPane mainGrid = new GridPane();
        mainGrid.setAlignment(Pos.CENTER);
        mainGrid.setHgap(20);
        mainGrid.setVgap(20);
        mainGrid.setPadding(new Insets(25));


        ColumnConstraints column1 = new ColumnConstraints();
        column1.setPercentWidth(32);

        ColumnConstraints column2 = new ColumnConstraints();
        column2.setPercentWidth(34);

        ColumnConstraints column3 = new ColumnConstraints();
        column3.setPercentWidth(34);

        mainGrid.getColumnConstraints().addAll(column1, column2, column3);


        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(50);

        RowConstraints row2 = new RowConstraints();
        row2.setPercentHeight(50);

        mainGrid.getRowConstraints().addAll(row1, row2);

        if (AppSessionNavigation.getInstance().getActiveVehicle() == null) {
            AppSessionNavigation.getInstance().setActiveVehicle(srvVehicle.getRandomVehicle());
        }

        VBox activeVehicleCard = initializeActiveVehiclePanel();
        mainGrid.add(activeVehicleCard, 0, 0, 1, 2);

        StackPane routeCard = initializeRouteCard();
        StackPane speedCard = initializeSimulationCard();
        StackPane mapCard = initializeMapCard();
        StackPane settingsCard = initializeSettingsCard();

        mainGrid.add(routeCard, 1, 0);
        mainGrid.add(speedCard, 1, 1);
        mainGrid.add(settingsCard, 2, 0);
        mainGrid.add(mapCard, 2, 1);
        return mainGrid;
    }

    private VBox initializeActiveVehiclePanel() {
        VBox card = new VBox(15);
        card.getStyleClass().add("vehicle-info-card");

        activeVehicle = AppSessionNavigation.getInstance().getActiveVehicle();

        Label sectionTag = new Label("ACTIVE VEHICLE");
        sectionTag.getStyleClass().add("module-tag");

        Label carName = new Label(activeVehicle.getBrand() + "\n" + activeVehicle.getModel());
        ColorUtils.updateBadgeColor(carName, activeVehicle.getEngineType(), "vehicle-name-label", List.of("vehicle-name-label-electric", "vehicle-name-label-gasoline", "vehicle-name-label-diesel"));

        Label engineBadge = new Label(activeVehicle.getStringEngineType());
        ColorUtils.updateBadgeColor(engineBadge, activeVehicle.getEngineType(), "badge", List.of("badge-electric", "badge-gasoline", "badge-diesel"));

        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerBox.getChildren().addAll(carName, spacer, engineBadge);

        VBox energyBox = initializer.initializeFuelStatus(activeVehicle, "module-tag1");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(15);
        statsGrid.setVgap(15);
        statsGrid.setPadding(new Insets(10, 0, 0, 0));

        statsGrid.add(initializer.createStatItem("YEAR", String.valueOf(activeVehicle.getReleaseYear()), "module-tag", "stat-value-label", List.of("stat-value-label-electric", "stat-value-label-gasoline", "stat-value-label-diesel"), activeVehicle), 0, 0);
        statsGrid.add(initializer.createStatItem("TOTAL KILOMETERS", activeVehicle.getTotalKilometres() + " km", "module-tag", "stat-value-label", List.of("stat-value-label-electric", "stat-value-label-gasoline", "stat-value-label-diesel"), activeVehicle), 1, 0);

        Region spacer1 = new Region();
        VBox.setVgrow(spacer1, Priority.ALWAYS);

        card.getChildren().addAll(sectionTag, headerBox, energyBox, statsGrid, spacer1);
        return card;
    }

    /**
     * The layers of a card: the blurred picture, the dark overlay, then the text
     */
    public StackPane createCard(String moduleTag, String titleText, String subtitleText, Image backgroundImage) {
        VBox content = new VBox(12);
        content.getStyleClass().add("menu-card-content");

        Label tag = new Label(moduleTag);
        tag.getStyleClass().add("module-tag");

        Label title = new Label(titleText);
        ColorUtils.updateBadgeColor(title, activeVehicle.getEngineType(), "vehicle-name-label", List.of("vehicle-name-label-electric", "vehicle-name-label-gasoline", "vehicle-name-label-diesel"));

        Label subtitle = new Label(subtitleText);
        subtitle.getStyleClass().add("menu-card-subtitle");
        subtitle.setWrapText(true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        content.getChildren().addAll(tag, title, subtitle, spacer);

        StackPane card = new StackPane(initializeCardBackground(backgroundImage), content);
        card.getStyleClass().add("menu-card");
        return card;
    }

    private StackPane initializeCardBackground(Image backgroundImage) {
        Region picture = new Region();
        BackgroundSize cover = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true);
        picture.setBackground(new Background(new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, cover)));

        Region overlay = new Region();
        overlay.getStyleClass().add("menu-card-overlay");

        StackPane background = new StackPane(picture, overlay);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(background.widthProperty());
        clip.heightProperty().bind(background.heightProperty());
        clip.setArcWidth(2 * CARD_RADIUS);
        clip.setArcHeight(2 * CARD_RADIUS);
        background.setClip(clip);
        return background;
    }

    /**
     * Blurs the drawing once and returns it as a picture, so that nothing is blurred again while the dashboard is displayed
     */
    private Image createBlurredPicture(Pane drawing, double blur, Effect colorEffect) {
        initializer.applyCSS("/style/global.css", drawing);
        new Scene(drawing, BACKGROUND_WIDTH, BACKGROUND_HEIGHT);
        GaussianBlur blurEffect = new GaussianBlur(blur);
        blurEffect.setInput(colorEffect);
        drawing.setEffect(blurEffect);

        //The blur makes the margins transparent, so they are left out
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.BLACK);
        parameters.setViewport(new Rectangle2D(2 * blur, 2 * blur, BACKGROUND_WIDTH - 4 * blur, BACKGROUND_HEIGHT - 4 * blur));
        return drawing.snapshot(parameters, null);
    }

    /**
     * MAP shows Europe with the registered cities. NAVIGATION shows the chosen journey, or a few neighbouring cities.
     */
    private void updateMapBackgrounds() {
        List<City> journey = Arrays.asList(sourceCity, destinationCity);
        if (mapBackground != null && journey.equals(navigationBackgroundJourney)) {
            return;
        }

        if (mapBackground == null) {
            MapComponents map = new MapComponents("map/world.svg");
            Pane mapPane = map.initializeMapView();
            mapPane.resize(BACKGROUND_WIDTH, BACKGROUND_HEIGHT);
            srvPointOfInterest.getOnlyCities().forEach(city -> map.addPin(city, 1));
            mapBackground = createBlurredPicture(mapPane, MAP_BLUR, MAP_DIMMING);
        }

        MapComponents map = new MapComponents("map/world.svg");
        Pane mapPane = map.initializeMapView();
        mapPane.resize(BACKGROUND_WIDTH, BACKGROUND_HEIGHT);
        if (sourceCity != null && destinationCity != null) {
            map.fitToPoints(journey);
            mapPane.getChildren().add(createJourneyLine(mapPane.getChildren().get(0)));
            map.setSourceCity(sourceCity);
            map.setDestinationCity(destinationCity);
        }
        else {
            City firstCity = srvPointOfInterest.getOnlyCities().get(0);
            List<City> nearbyCities = srvPointOfInterest.getOnlyCities().stream()
                    .sorted(Comparator.comparingDouble(city -> CalculationsService.HavesineDistance(firstCity, city)))
                    .limit(NEARBY_CITIES).toList();
            map.fitToPoints(nearbyCities);
            nearbyCities.forEach(city -> map.addPin(city, 1.5));
        }
        navigationBackground = createBlurredPicture(mapPane, MAP_BLUR, MAP_DIMMING);
        navigationBackgroundJourney = journey;
    }

    private Line createJourneyLine(Node mapGroup) {
        double[] source = Physics.convertToSvg(sourceCity.getX(), sourceCity.getY());
        double[] destination = Physics.convertToSvg(destinationCity.getX(), destinationCity.getY());
        Point2D start = mapGroup.localToParent(source[0], source[1]);
        Point2D end = mapGroup.localToParent(destination[0], destination[1]);

        Line line = new Line(start.getX(), start.getY(), end.getX(), end.getY());
        line.setStroke(Color.WHITE);
        line.setStrokeWidth(6);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        return line;
    }

    /**
     * SETTINGS shows the active vehicle, in the color of its engine type
     */
    private Image createSettingsBackground() {
        Group lineArt = new GeneralVehicleInformationForm(initializer).createVehicleLineArt(activeVehicle);
        lineArt.setScaleX(1.25);
        lineArt.setScaleY(1.25);
        lineArt.relocate(120, 260);
        return createBlurredPicture(new Pane(lineArt), DRAWING_BLUR, null);
    }

    /**
     * SIMULATION shows a speedometer, in the color of the active vehicle
     */
    private Image createSimulationBackground() {
        double centerX = 370;
        double centerY = 320;

        Pane drawing = new Pane();
        Arc scale = new Arc(centerX, centerY, 165, 165, -30, 240);
        Circle hub = new Circle(centerX, centerY, 14);
        drawing.getChildren().addAll(scale, hub, createGaugeLine(centerX, centerY, 14, 118, 50));
        for (int angle = -30; angle <= 210; angle += 20) {
            drawing.getChildren().add(createGaugeLine(centerX, centerY, 135, 153, angle));
        }

        for (Node shape : drawing.getChildren()) {
            GeneralVehicleInformationForm.applyLineArtStyle((Shape) shape, activeVehicle.getEngineType());
            shape.setStyle("-fx-stroke-width: 6px;");
        }
        return createBlurredPicture(drawing, DRAWING_BLUR, null);
    }

    private Line createGaugeLine(double centerX, double centerY, double startRadius, double endRadius, double angle) {
        double x = Math.cos(Math.toRadians(angle));
        double y = -Math.sin(Math.toRadians(angle));
        return new Line(centerX + startRadius * x, centerY + startRadius * y, centerX + endRadius * x, centerY + endRadius * y);
    }


    private StackPane initializeSettingsCard() {
        StackPane settingsCard = createCard("SYS-02", "SETTINGS", "Select a different vehicle", createSettingsBackground());
        settingsCard.setOnMouseClicked(event -> {
            var currentScene = settingsCard.getScene();
            navigateToSettings(currentScene);
        });

        return settingsCard;
    }

    private StackPane initializeMapCard() {
        StackPane mapCard = createCard("MAP-04", "MAP", "Explore all registered cities and points of interest", mapBackground);

        mapCard.setOnMouseClicked(event -> {
            var currentScene = mapCard.getScene();
            MapView mapView = new MapView(srvPointOfInterest,
                    () -> currentScene.setRoot(new DashboardView(srvVehicle, srvPointOfInterest))
            );
            currentScene.setRoot(mapView);
        });

        return mapCard;
    }

    private StackPane initializeSimulationCard() {
        StackPane simulationCard = createCard("SYS-03", "SIMULATION", "Start the simulation", createSimulationBackground());

        simulationCard.setOnMouseClicked(event -> {
            navigateToSimulation(simulationCard.getScene());
        });
        return simulationCard;
    }

    private StackPane initializeRouteCard() {
        this.sourceCity = AppSessionNavigation.getInstance().getSourceCity();
        this.destinationCity = AppSessionNavigation.getInstance().getDestinationCity();
        updateMapBackgrounds();

        String subtitleText = "";
        if (sourceCity != null && destinationCity != null) {
            subtitleText = sourceCity.getName() + " -> " + destinationCity.getName() + "\nLinear distance: " + (int) Math.ceil(CalculationsService.HavesineDistance(sourceCity, destinationCity)) + " km";
        }

        else {
            subtitleText = "Begin a journey";
        }

        StackPane routeCard = createCard("NAV-01", "NAVIGATION", subtitleText, navigationBackground);

        routeCard.setOnMouseClicked(event -> {
            navigateToNavigation(routeCard.getScene());
        });
        return routeCard;
    }

    private void navigateToNavigation(Scene currentScene) {
        NavigationView navigationView = new NavigationView(
                srvVehicle,
                srvPointOfInterest,
                () -> currentScene.setRoot(new DashboardView(srvVehicle, srvPointOfInterest))
        );
        currentScene.setRoot(navigationView);
    }

    private void navigateToSimulation(Scene currentScene) {
        SimulationView simulationView = new SimulationView(srvVehicle, srvPointOfInterest,
                () -> currentScene.setRoot(new DashboardView(srvVehicle, srvPointOfInterest)),
                () -> navigateToNavigation(currentScene)
        );
        currentScene.setRoot(simulationView);
    }

    private void navigateToSettings(Scene currentScene) {
        SettingsView settingsView = new SettingsView(srvVehicle,
                () -> currentScene.setRoot(new DashboardView(srvVehicle, srvPointOfInterest))
        );
        currentScene.setRoot(settingsView);
    }

    private HBox initializeFooter() {
        HBox footer = new HBox();
        footer.getStyleClass().add("hud-footer");
        footer.setAlignment(Pos.CENTER_LEFT);

        Label creditsLabel = new Label("DEVELOPED WITH ❤ BY ALEXANDRA");
        creditsLabel.getStyleClass().add("footer-credits");

        String uriString = "https://github.com/alebalatici";
        Tooltip githubTooltip = new Tooltip(uriString);
        githubTooltip.setShowDelay(Duration.millis(200));
        githubTooltip.getStyleClass().add("hud-tooltip");
        Tooltip.install(creditsLabel, githubTooltip);

        creditsLabel.setOnMouseClicked(event -> {
            try {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(uriString));
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        footer.getChildren().addAll(spacer, creditsLabel);
        return footer;
    }
}