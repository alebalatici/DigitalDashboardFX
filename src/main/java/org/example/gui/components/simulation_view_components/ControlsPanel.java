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

import java.util.function.Consumer;

public class ControlsPanel {
    private final Initializer initializer;
    private final PointOfInterestService srvPointOfInterest;
    private final Vehicle activeVehicle;
    private final Runnable onConnectivityChanged;
    private final Consumer<RoutingCriterion> onCriterionSelected;

    private ComboBox<RoutingCriterion> criterionBox;

    /**
     * @param onConnectivityChanged Runs after a save that rebuilt the graph
     * @param onCriterionSelected Receives the criterion picked by the user, without a save
     */
    public ControlsPanel(Initializer initializer, PointOfInterestService srvPointOfInterest, Vehicle activeVehicle, Runnable onConnectivityChanged, Consumer<RoutingCriterion> onCriterionSelected) {
        this.initializer = initializer;
        this.srvPointOfInterest = srvPointOfInterest;
        this.activeVehicle = activeVehicle;
        this.onConnectivityChanged = onConnectivityChanged;
        this.onCriterionSelected = onCriterionSelected;
    }

    private void initializeRoutingCriterionBox() {
        criterionBox = new ComboBox<>();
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
        criterionBox.setMinWidth(Region.USE_PREF_SIZE);
        criterionBox.setOnAction(event -> {
            //showActiveCriterion() also changes the value, but only to the one that is already in the session
            if (criterionBox.getValue() != AppSessionTelemetryPreferences.getInstance().getRoutingCriterion()) {
                onCriterionSelected.accept(criterionBox.getValue());
            }
        });
    }

    /**
     * Displays the criterion from the session, after it was changed outside this panel
     */
    public void showActiveCriterion() {
        criterionBox.setValue(AppSessionTelemetryPreferences.getInstance().getRoutingCriterion());
    }

    private HBox initializeRoutingCriterionEditGroup() {
        Label label = new Label("ROUTING CRITERION");
        label.setWrapText(true);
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

        TextField textFieldGraphConectivity = new TextField();
        VBox editGraphConectivity = initializer.initializeEditGroup(textFieldGraphConectivity, "GRAPH CONNECTIVITY DISTANCE", "Current: " + srvPointOfInterest.getMaxConnectDistanceKm(), srvPointOfInterest::validateMaxConnectDistanceKm);

        initializeRoutingCriterionBox();
        HBox editRoutingCriterion = initializeRoutingCriterionEditGroup();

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

                boolean distanceChanged = Double.compare(maxConectivityKm, srvPointOfInterest.getMaxConnectDistanceKm()) != 0;

                //A rebuild gives every edge a new random traffic, so it is avoided when the distance is the same
                if (distanceChanged) {
                    srvPointOfInterest.rebuildGraph(maxConectivityKm);
                    textFieldGraphConectivity.setPromptText("Current: " + maxConectivityKm);
                }

                initializer.showMessageLabel(verificationLabel, "SAVED", "succesfull-verification");

                if (distanceChanged && onConnectivityChanged != null) {
                    onConnectivityChanged.run();
                }
            }

            catch (Exception exception) {
                initializer.showMessageLabel(verificationLabel, "SAVE FAILED: " + exception.getMessage().trim(), "error-verification");
            }
        });

        editGroup.getChildren().addAll(editRoutingCriterion, editGraphConectivity, saveBox);
        return editGroup;
    }
}
