package org.example.gui.components.simulation_view_components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.calculations.PointOfInterestService;
import org.example.calculations.RoutingCriterion;
import org.example.core.Vehicle;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;
import org.example.session.AppSessionTelemetryPreferences;
import org.example.utils.StringUtils;

public class ControlsPanel {
    private final Initializer initializer;
    private final PointOfInterestService srvPointOfInterest;
    private final Vehicle activeVehicle;
    private final Runnable onSettingsPressed;
    private final Runnable onRoutingSettingsChanged;

    /**
     * @param onRoutingSettingsChanged Runs after a save that changed the connectivity distance or the routing criterion
     */
    public ControlsPanel(Initializer initializer, PointOfInterestService srvPointOfInterest, Vehicle activeVehicle, Runnable onSettingsPressed, Runnable onRoutingSettingsChanged) {
        this.initializer = initializer;
        this.srvPointOfInterest = srvPointOfInterest;
        this.activeVehicle = activeVehicle;
        this.onSettingsPressed = onSettingsPressed;
        this.onRoutingSettingsChanged = onRoutingSettingsChanged;
    }

    private ComboBox<RoutingCriterion> initializeRoutingCriterionBox() {
        ComboBox<RoutingCriterion> criterionBox = new ComboBox<>();
        criterionBox.getItems().addAll(RoutingCriterion.values());
        criterionBox.setValue(AppSessionTelemetryPreferences.getInstance().getRoutingCriterion());
        criterionBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(RoutingCriterion criterion) {
                return criterion == null ? "" : criterion.name().replace('_', ' ');
            }

            @Override
            public RoutingCriterion fromString(String text) {
                return RoutingCriterion.valueOf(text.replace(' ', '_'));
            }
        });
        criterionBox.getStyleClass().add("custom-combo-box");
        return criterionBox;
    }

    private HBox initializeRoutingCriterionEditGroup(ComboBox<RoutingCriterion> criterionBox) {
        Label label = new Label("ROUTING CRITERION");
        label.getStyleClass().add("edit-group-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox criterionGroup = new HBox(15);
        criterionGroup.setAlignment(Pos.CENTER_LEFT);
        criterionGroup.getStyleClass().add("custom-edit-group");
        criterionGroup.getChildren().addAll(label, spacer, criterionBox);
        return criterionGroup;
    }

    public VBox initializeRoutingEditGroup() {
        VBox editGroup = new VBox(15);

        Label subtitle = new Label("GRAPH CONECTIVITY RANGE");
        subtitle.getStyleClass().addAll("card-section-title");

        TextField textFieldGraphConectivity = new TextField();
        VBox editGraphConectivity = initializer.initializeEditGroup(textFieldGraphConectivity, "GRAPH CONECTIVITY DISTANCE", "Current: " + srvPointOfInterest.getMaxConnectDistanceKm(), srvPointOfInterest::validateMaxConnectDistanceKm);

        ComboBox<RoutingCriterion> criterionBox = initializeRoutingCriterionBox();
        HBox editRoutingCriterion = initializeRoutingCriterionEditGroup(criterionBox);

        HBox saveBox = new HBox(10);
        saveBox.setAlignment(Pos.CENTER_LEFT);
        saveBox.setPadding(new Insets(4, 12, 0, 12));

        Button saveButton = new Button("SAVE CHANGES");
        ColorUtils.updateCustomizeButtonColor(saveButton, activeVehicle.getEngineType());

        Label verificationLabel = new Label();
        verificationLabel.getStyleClass().add("save-message");
        verificationLabel.setMinHeight(Region.USE_PREF_SIZE);
        initializer.initializeMessageLabel(verificationLabel);

        saveButton.setMinWidth(Region.USE_PREF_SIZE);
        saveBox.getChildren().addAll(saveButton, verificationLabel);

        saveButton.setOnMouseClicked(event -> {
            try {
                srvPointOfInterest.validateMaxConnectDistanceKm(textFieldGraphConectivity.getText());

                double maxConectivityKm = StringUtils.parseDoubleOrDefault(textFieldGraphConectivity.getText(), srvPointOfInterest.getMaxConnectDistanceKm());

                AppSessionTelemetryPreferences preferences = AppSessionTelemetryPreferences.getInstance();
                boolean distanceChanged = Double.compare(maxConectivityKm, srvPointOfInterest.getMaxConnectDistanceKm()) != 0;
                boolean criterionChanged = criterionBox.getValue() != preferences.getRoutingCriterion();

                //A rebuild gives every edge a new random traffic, so it is avoided when only the criterion is different
                if (distanceChanged) {
                    srvPointOfInterest.rebuildGraph(maxConectivityKm);
                    textFieldGraphConectivity.setPromptText("Current: " + maxConectivityKm);
                }
                preferences.setRoutingCriterion(criterionBox.getValue());

                initializer.showMessageLabel(verificationLabel, "SAVED", "succesfull-verification");

                if ((distanceChanged || criterionChanged) && onRoutingSettingsChanged != null) {
                    onRoutingSettingsChanged.run();
                }
            }

            catch (Exception exception) {
                initializer.showMessageLabel(verificationLabel, "SAVE FAILED: " + exception.getMessage().trim(), "error-verification");
            }
        });

        editGroup.getChildren().addAll(subtitle, editGraphConectivity, editRoutingCriterion, saveBox);
        return editGroup;
    }

    public HBox initializeCarSettingsEditGroup() {
        Label carTitle = new Label(activeVehicle.getBrand() + "\n" + activeVehicle.getModel());
        ColorUtils.updateBadgeColor(carTitle, activeVehicle.getEngineType(), "customizable-label", initializer.getIngeritedClasses("customizable-label"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button changeVehicleButton = new Button("CHANGE VEHICLE");
        ColorUtils.updateCustomizeButtonColor(changeVehicleButton, activeVehicle.getEngineType());

        changeVehicleButton.setOnMouseClicked(event -> {
            if (onSettingsPressed != null) {
                onSettingsPressed.run();
            }
        });

        HBox vehicleSettingsBox = new HBox(15);
        vehicleSettingsBox.getChildren().addAll(carTitle, spacer, changeVehicleButton);
        return vehicleSettingsBox;
    }
}
