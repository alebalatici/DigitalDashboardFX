package org.example.gui.components.settings_view_components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.core.Vehicle;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

import java.util.function.Function;

/**
 * The parts shared by the cards from the settings
 */
class SettingsFormControls {
    private SettingsFormControls() {}

    static VBox createCard(String titleText, Node... content) {
        Label title = new Label(titleText);
        title.getStyleClass().add("card-section-title");

        VBox card = new VBox(15, title);
        card.getStyleClass().add("control-panel");
        card.setPadding(new Insets(25));
        card.getChildren().addAll(content);
        return card;
    }

    static <T> ComboBox<T> createComboBox(T[] options, T selected, Function<T, String> textOf) {
        ComboBox<T> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(options);
        comboBox.setValue(selected);
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(T option) {
                return option == null ? "" : textOf.apply(option);
            }

            @Override
            public T fromString(String text) {
                return comboBox.getValue();
            }
        });
        comboBox.getStyleClass().add("custom-combo-box");
        comboBox.setMinWidth(Region.USE_PREF_SIZE);
        return comboBox;
    }

    static HBox createChoiceRow(String labelText, ComboBox<?> comboBox) {
        Label label = new Label(labelText);
        label.getStyleClass().add("edit-group-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(15, label, spacer, comboBox);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("custom-edit-group");
        return row;
    }

    /**
     * A control that has no effect on the active vehicle: visible, but disabled, with the reason below it
     */
    static VBox createInactiveGroup(Node control, String reason) {
        control.setDisable(true);
        Label reasonLabel = new Label(reason);
        reasonLabel.getStyleClass().addAll("status-label", "status-inactive");

        VBox group = new VBox(10, control, reasonLabel);
        group.getStyleClass().add("inactive-group");
        return group;
    }

    /**
     * @param onSave Applies the values. An exception means that nothing was saved, and its message is displayed
     */
    static HBox createSaveRow(Initializer initializer, Vehicle activeVehicle, Runnable onSave) {
        Label messageLabel = new Label();
        initializer.initializeMessageLabel(messageLabel);

        Button saveButton = new Button("SAVE CHANGES");
        saveButton.setMinWidth(Region.USE_PREF_SIZE);
        ColorUtils.updateCustomizeButtonColor(saveButton, activeVehicle.getEngineType());
        saveButton.setOnAction(event -> {
            try {
                onSave.run();
                initializer.showMessageLabel(messageLabel, "SAVED", "succesfull-verification");
            }

            catch (Exception exception) {
                initializer.showMessageLabel(messageLabel, "SAVE FAILED: " + exception.getMessage().trim(), "error-verification");
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox saveRow = new HBox(10, messageLabel, spacer, saveButton);
        saveRow.setAlignment(Pos.CENTER_LEFT);
        saveRow.setPadding(new Insets(15));
        return saveRow;
    }
}
