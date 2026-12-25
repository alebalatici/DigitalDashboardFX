package org.example.gui.components.simulation_view_components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.core.Vehicle;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

public class TelemetryPanel {
    private final Vehicle activeVehicle;
    private final Initializer initializer;

    private Label speedValueLabel;
    private Label rpmValueLabel;
    private Label fuelLabel;
    private ProgressBar fuelBar;
    private String fuelLabelTitle;

    public TelemetryPanel(Vehicle activeVehicle, Initializer initializer) {
        this.activeVehicle = activeVehicle;
        this.initializer = initializer;
    }

    private VBox createGaugeWidget(String titleText, Label valueLabel, String unit) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("gauge-widget");

        Label titleLabel = new Label(titleText);
        titleLabel.getStyleClass().add("stat-label");

        ColorUtils.updateBadgeColor(valueLabel, activeVehicle.getEngineType(), "vehicle-name-label", initializer.getIngeritedClasses("vehicle-name-label"));

        Label unitLabel = new Label(unit);
        unitLabel.getStyleClass().add("stat-label");

        box.getChildren().addAll(titleLabel, valueLabel, unitLabel);
        return box;
    }

    public VBox initializeTelemetryPanel() {
        VBox telemetryPanel = new VBox(15);
        telemetryPanel.getStyleClass().add("vehicle-card");
        telemetryPanel.setPadding(new Insets(20));
        telemetryPanel.setPrefHeight(340);

        Label title = new Label("VEHICLE LIVE TELEMETRY");
        title.getStyleClass().add("card-section-title");

        HBox gaugesBox = new HBox(30);
        gaugesBox.setAlignment(Pos.CENTER);
        gaugesBox.setPadding(new Insets(10, 0, 10, 0));

        boolean isElectric = activeVehicle.getEngineType() == Vehicle.EngineType.ELECTRIC;

        speedValueLabel = new Label("0");
        VBox speedBox = createGaugeWidget("SPEED", speedValueLabel, "km/h");

        rpmValueLabel = new Label("0");
        VBox rpmBox = createGaugeWidget(isElectric ? "MOTOR POWER" : "ENGINE SPEED", rpmValueLabel, isElectric ? "kW" : "RPM");

        gaugesBox.getChildren().addAll(speedBox, rpmBox);

        VBox energyBox = initializeFuelStatus();

        telemetryPanel.getChildren().addAll(title, gaugesBox, energyBox);
        return telemetryPanel;
    }


    private VBox initializeFuelStatus() {
        VBox fuelStatus = new VBox(5);
        if (activeVehicle.getEngineType() == Vehicle.EngineType.ICE_DIESEL || activeVehicle.getEngineType() == Vehicle.EngineType.ICE_GASOLINE) {
            fuelLabelTitle = "CURRENT FUEL LEVEL";
        } else {
            fuelLabelTitle = "CURRENT CHARGE LEVEL";
        }

        double percentage = (activeVehicle.getCurrentFuel() / activeVehicle.getFuelCapacity()) * 100;
        fuelLabel = new Label(fuelLabelTitle + " (" + (int) Math.floor(percentage) + "%)");
        fuelLabel.getStyleClass().add("stat-label");

        fuelBar = new ProgressBar(percentage / 100.0);
        fuelBar.setMaxWidth(Double.MAX_VALUE);
        fuelBar.getStyleClass().add("neon-progress-bar");
        ColorUtils.updateProgressBarColor(fuelBar, activeVehicle.getEngineType());

        fuelStatus.getChildren().addAll(fuelLabel, fuelBar);
        return fuelStatus;
    }

    // 🔄 Metode de actualizare în timp real din animație:

    public void updateTelemetry(double speedKmH, double currentFuelLiters) {
        // Actualizare viteză
        speedValueLabel.setText(String.valueOf((int) Math.round(speedKmH)));

        // Calcul RPM / KW în funcție de viteză și tip motor
        if (speedKmH <= 0) {
            rpmValueLabel.setText("0");
        } else if (activeVehicle.getEngineType() == Vehicle.EngineType.ELECTRIC) {
            // Pentru mașini electrice: putere instantanee în kW
            int kw = (int) (speedKmH * 0.85 + (Math.random() * 5));
            rpmValueLabel.setText(String.valueOf(kw));
        } else {
            // Pentru motoare termice: simulează plaja de RPM (1200 - 3500)
            int rpm = (int) (1100 + (speedKmH % 35) * 65 + (Math.random() * 100));
            rpmValueLabel.setText(String.valueOf(rpm));
        }

        // Actualizare Combustibil / Baterie
        double ratio = Math.max(0.0, Math.min(1.0, currentFuelLiters / activeVehicle.getFuelCapacity()));
        int percentage = (int) Math.floor(ratio * 100);

        fuelLabel.setText(fuelLabelTitle + " (" + percentage + "%)");
        fuelBar.setProgress(ratio);
    }

    public void resetTelemetry() {
        speedValueLabel.setText("0");
        rpmValueLabel.setText("0");
        updateTelemetry(0, activeVehicle.getCurrentFuel());
    }
}