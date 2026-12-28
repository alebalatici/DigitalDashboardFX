package org.example.gui.components.settings_view_components;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Locale;

/**
 * A slider with its name on the left and its current value, in steps, on the right
 */
public class ParameterSlider extends VBox {
    private final Slider slider = new Slider();
    private final Label valueLabel = new Label();
    private final double step;
    private final String unit;

    public ParameterSlider(String labelText, double minValue, double maxValue, double step, double currentValue, String unit) {
        super(10);
        this.step = step;
        this.unit = unit;
        setPadding(new Insets(8, 12, 8, 12));

        Label label = new Label(labelText);
        label.getStyleClass().add("edit-group-label");
        valueLabel.getStyleClass().add("parameter-value");
        valueLabel.setMinWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        slider.setMin(minValue);
        slider.setMax(maxValue);
        slider.setBlockIncrement(step);
        slider.setValue(currentValue);
        slider.valueProperty().addListener((observable, oldValue, newValue) -> showValue());
        //The track exists only after the slider receives its skin
        slider.skinProperty().addListener((observable, oldSkin, newSkin) -> showValue());
        showValue();

        getChildren().addAll(new HBox(10, label, spacer, valueLabel), slider);
    }

    public double getValue() {
        return Math.round(slider.getValue() / step) * step;
    }

    private void showValue() {
        valueLabel.setText(String.format(Locale.ROOT, step < 1 ? "%.1f %s" : "%.0f %s", getValue(), unit));

        Node track = slider.lookup(".track");
        if (track != null) {
            double percentage = (slider.getValue() - slider.getMin()) / (slider.getMax() - slider.getMin()) * 100;
            track.setStyle(String.format(Locale.ROOT, "-fx-background-color: linear-gradient(to right, #FF0055 %.2f%%, #1a1a2e %.2f%%);", percentage, percentage));
        }
    }
}
