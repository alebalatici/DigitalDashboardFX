package org.example.gui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.example.calculations.VehicleService;
import org.example.core.Vehicle;
import org.example.gui.components.settings_view_components.CustomizeVehicleForm;
import org.example.gui.components.settings_view_components.GeneralVehicleInformationForm;
import org.example.gui.components.settings_view_components.TelemetryForm;
import org.example.session.AppSessionNavigation;
import org.example.gui.utils.AutoCompleteHelper;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

public class SettingsView extends BorderPane {
    private final Runnable onHomePressed;
    private final Initializer initializer = new Initializer();

    private final VehicleService srvVehicle;

    Vehicle activeVehicle;

    private final VBox dynamicContent = new VBox(20);

    private GeneralVehicleInformationForm generalVehicleInformation;
    private CustomizeVehicleForm customizablePane;
    private TelemetryForm telemetryPane;

    public SettingsView(VehicleService srvVehicle, Runnable onHomePressed) {
        this.srvVehicle = srvVehicle;
        this.onHomePressed = onHomePressed;
        initializer.applyCSS("/style/settings_view.css", this);
        initializeSettingsViewComponents();
    }

    public void refreshUI() {
        this.activeVehicle = AppSessionNavigation.getInstance().getActiveVehicle();
        dynamicContent.getChildren().clear();

        if (activeVehicle != null) {
            HBox header = initializeHeader();
            VBox activeVehicleCard = initializeActiveVehicleCard();
            VBox vehicleSelectionCard = initializeVehicleSelectionCard();
            VBox vehicleCustomizeForm = customizablePane.initializeCustomizablePane(activeVehicle);
            dynamicContent.getChildren().addAll(header, activeVehicleCard, vehicleSelectionCard, vehicleCustomizeForm);
        }
    }

    //Only the summary card is rebuilt, so the form keeps its confirmation message and the unsaved values
    private void refreshActiveVehicleCard() {
        dynamicContent.getChildren().set(1, initializeActiveVehicleCard());
    }

    public void initializeSettingsViewComponents() {
        this.getStyleClass().add("root");

        VBox mainCountainer = new VBox(20);
        mainCountainer.setPadding(new Insets(25));
        mainCountainer.setPrefWidth(380);

        activeVehicle = AppSessionNavigation.getInstance().getActiveVehicle();
        generalVehicleInformation = new GeneralVehicleInformationForm(initializer);
        customizablePane = new CustomizeVehicleForm(initializer, srvVehicle, this::refreshActiveVehicleCard);
        telemetryPane = new TelemetryForm(initializer, srvVehicle);

        mainCountainer.getChildren().add(dynamicContent);
        refreshUI();

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(mainCountainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("custom-scroll-pane");

        StackPane centerWrapper = new StackPane(scrollPane);
        centerWrapper.setAlignment(Pos.CENTER);
        this.setCenter(centerWrapper);
    }

    /**
     * The search field is on the left and the drawing of the active vehicle on the right
     */
    private VBox initializeVehicleSelectionCard() {
        VBox selectionCard = new VBox(10);
        selectionCard.getStyleClass().add("control-panel");
        selectionCard.setPadding(new Insets(25));

        Label cardTitle = new Label("VEHICLE SELECTION");
        cardTitle.getStyleClass().add("card-section-title");

        TextField chooseNewVehicle = new TextField();
        AutoCompleteHelper.setupAutoCompleteVehicle(chooseNewVehicle, srvVehicle, selectedVehicle -> {
            AppSessionNavigation.getInstance().setActiveVehicle(selectedVehicle);
            refreshUI();
        });

        VBox chooseBox = initializer.initializeInputGroup(chooseNewVehicle, "CHOOSE A NEW VEHICLE", "Brand, model or release year...");
        chooseBox.setAlignment(Pos.CENTER_LEFT);
        chooseBox.setMinWidth(240);
        chooseBox.setPrefWidth(320);

        StackPane vehicleDrawing = new StackPane(generalVehicleInformation.createVehicleLineArt(activeVehicle));
        HBox.setHgrow(vehicleDrawing, Priority.ALWAYS);

        HBox selectionContent = new HBox(30, chooseBox, vehicleDrawing);
        selectionCard.getChildren().addAll(cardTitle, selectionContent);
        return selectionCard;
    }

    private VBox initializeTelemetryForm() {
        VBox telemetryForm = new VBox(15);
        telemetryForm.getStyleClass().add("control-panel");
        telemetryForm.setPadding(new Insets(25));

        Label telemetryTitle = new Label("TELEMETRY & SIMULATION LIMITS");
        telemetryTitle.getStyleClass().add("card-section-title");

        VBox telemetryPanel = telemetryPane.initializeTelemetryPane(activeVehicle);
        //

        telemetryForm.getChildren().addAll(telemetryTitle, telemetryPanel);
        return telemetryForm;
    }

    private HBox initializeHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(15);

        Button homeButton = new Button("HOME");
        ColorUtils.updateCustomizeButtonColor(homeButton, activeVehicle.getEngineType());

        homeButton.setOnAction(e -> {
            if (onHomePressed != null) {
                onHomePressed.run();
            }
        });

        Label title = new Label("SYSTEM SETTINGS");
        title.getStyleClass().add("navigation-system-title");

        header.getChildren().addAll(homeButton, title);
        return header;
    }

    private VBox initializeActiveVehicleCard() {
        VBox card = new VBox(15);
        card.getStyleClass().add("vehicle-card");
        card.setPadding(new Insets(20));

        VBox generalCarInformation = generalVehicleInformation.initializeGeneralVehicleInformation(activeVehicle);
        VBox fuelStatus = initializer.initializeFuelStatus(activeVehicle, "stat-label");

        card.getChildren().addAll(generalCarInformation, fuelStatus);
        return card;
    }
}