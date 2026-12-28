package org.example.gui.components.simulation_view_components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.calculations.EnergyModel;
import org.example.core.Vehicle;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

import java.util.Locale;

public class TelemetryPanel {
    private final Vehicle activeVehicle;
    private final Initializer initializer;

    private Label speedValueLabel;
    private Label rpmValueLabel;
    private Label fuelLabel;
    private ProgressBar fuelBar;
    private String fuelLabelTitle;
    private Label odometerValueLabel;
    private Label remainingValueLabel;
    private double routeDistanceKm = 0;

    public TelemetryPanel(Vehicle activeVehicle, Initializer initializer) {
        this.activeVehicle = activeVehicle;
        this.initializer = initializer;
    }

    public Vehicle getActiveVehicle() {
        return activeVehicle;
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
        VBox telemetryPanel = new VBox(8);
        telemetryPanel.getStyleClass().add("vehicle-card");
        telemetryPanel.setPadding(new Insets(12, 20, 12, 20));

        Label title = new Label("VEHICLE LIVE TELEMETRY");
        title.getStyleClass().add("card-section-title");

        HBox gaugesBox = new HBox(30);
        gaugesBox.setAlignment(Pos.CENTER);
        gaugesBox.setFillHeight(false);

        boolean isElectric = activeVehicle.getEngineType() == Vehicle.EngineType.ELECTRIC;

        speedValueLabel = new Label("0");
        VBox speedBox = createGaugeWidget("SPEED", speedValueLabel, "km/h");

        rpmValueLabel = new Label("0");
        VBox rpmBox = createGaugeWidget(isElectric ? "MOTOR POWER" : "ENGINE SPEED", rpmValueLabel, isElectric ? "kW" : "RPM");

        gaugesBox.getChildren().addAll(speedBox, rpmBox);

        VBox energyBox = initializeFuelStatus();

        HBox distanceBox = initializeDistanceStatus();

        telemetryPanel.getChildren().addAll(title, gaugesBox, energyBox, distanceBox);
        return telemetryPanel;
    }

    private HBox initializeDistanceStatus() {
        odometerValueLabel = new Label();
        remainingValueLabel = new Label();
        updateDistance(0);

        HBox distanceStatus = new HBox(20);
        distanceStatus.getChildren().addAll(createDistanceItem("ODOMETER", odometerValueLabel), createDistanceItem("REMAINING", remainingValueLabel));
        return distanceStatus;
    }

    private VBox createDistanceItem(String titleText, Label valueLabel) {
        Label titleLabel = new Label(titleText);
        titleLabel.getStyleClass().add("stat-label");
        valueLabel.getStyleClass().add("stat-value");

        VBox item = new VBox(titleLabel, valueLabel);
        item.setPrefWidth(0);
        HBox.setHgrow(item, Priority.ALWAYS);
        return item;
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
            //The average power: the energy for 100 km, used at this speed
            int kw = (int) Math.round(EnergyModel.getConsumptionPer100Km(activeVehicle, speedKmH) * speedKmH / 100);
            rpmValueLabel.setText(String.valueOf(kw));
        } else {
            // Pentru motoare termice: simulează plaja de RPM (1200 - 3500)
            int rpm = (int) (1100 + (speedKmH % 35) * 65 + (Math.random() * 100));
            rpmValueLabel.setText(String.valueOf(rpm));
        }

        updateFuelLevel(currentFuelLiters);
    }

    /**
     * Called on every frame of the animation. The odometer is only displayed: the vehicle's total kilometres are not modified.
     */
    public void updateProgress(double currentFuelLiters, double travelledKm) {
        updateFuelLevel(currentFuelLiters);
        updateDistance(travelledKm);
    }

    public void setRouteDistance(double routeDistanceKm) {
        this.routeDistanceKm = routeDistanceKm;
        updateDistance(0);
    }

    private void updateDistance(double travelledKm) {
        odometerValueLabel.setText(String.format(Locale.ROOT, "%.1f km", activeVehicle.getTotalKilometres() + travelledKm));
        remainingValueLabel.setText(String.format(Locale.ROOT, "%.1f km", Math.max(0, routeDistanceKm - travelledKm)));
    }

    private void updateFuelLevel(double currentFuelLiters) {
        // Actualizare Combustibil / Baterie
        double ratio = Math.max(0.0, Math.min(1.0, currentFuelLiters / activeVehicle.getUsableCapacity()));
        int percentage = (int) Math.floor(ratio * 100);

        fuelLabel.setText(fuelLabelTitle + " (" + percentage + "%)");
        fuelBar.setProgress(ratio);
    }

    public void resetTelemetry() {
        speedValueLabel.setText("0");
        rpmValueLabel.setText("0");
        updateTelemetry(0, activeVehicle.getUsableFuel());
        updateDistance(0);
    }
}