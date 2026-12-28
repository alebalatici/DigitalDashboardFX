package org.example.gui.components.settings_view_components;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.example.calculations.DistancePreference;
import org.example.calculations.ServiceException;
import org.example.calculations.VehicleService;
import org.example.core.Vehicle;
import org.example.gui.utils.Initializer;
import org.example.session.AppSessionNavigation;
import org.example.session.AppSessionTelemetryPreferences;
import org.example.utils.StringUtils;

/**
 * The speed of the vehicle and the driving hours after which the driver must stop
 */
public class TelemetryForm {
    private static final double SLOWEST_SPEED = 30;
    private static final double FASTEST_SPEED = 200;

    private final Initializer initializer;
    private final VehicleService srvVehicle;
    private final Runnable onRefreshRequired;

    public TelemetryForm(Initializer initializer, VehicleService srvVehicle, Runnable onRefreshRequired) {
        this.initializer = initializer;
        this.srvVehicle = srvVehicle;
        this.onRefreshRequired = onRefreshRequired;
    }

    public VBox initializeTelemetryCard(Vehicle activeVehicle) {
        AppSessionTelemetryPreferences preferences = AppSessionTelemetryPreferences.getInstance();

        ComboBox<DistancePreference> speedPreference = SettingsFormControls.createComboBox(DistancePreference.values(), preferences.getDistancePreference(), this::getSpeedPreferenceText);
        ParameterSlider minSpeed = new ParameterSlider("MINIMUM CRUISING SPEED", SLOWEST_SPEED, FASTEST_SPEED, 5, preferences.getCustomMinSpeed(), "km/h");
        ParameterSlider maxSpeed = new ParameterSlider("MAXIMUM CRUISING SPEED", SLOWEST_SPEED, FASTEST_SPEED, 5, preferences.getCustomMaxSpeed(), "km/h");

        VBox customSpeeds = new VBox(15, minSpeed, maxSpeed);
        customSpeeds.visibleProperty().bind(speedPreference.valueProperty().isEqualTo(DistancePreference.CUSTOM));
        customSpeeds.managedProperty().bind(customSpeeds.visibleProperty());

        TextField speedLimit = new TextField();
        VBox editSpeedLimit = initializer.initializeEditGroup(speedLimit, "SPEED LIMIT (KM/H)", getCurrentSpeedLimitText(), srvVehicle::validateMaxSpeed);

        ParameterSlider hoursBeforeRest = new ParameterSlider("DRIVING HOURS BEFORE A BREAK", 2, 6, 0.5, preferences.getMaxDriveHoursBeforeRest(), "h");
        ParameterSlider hoursBeforeHotel = new ParameterSlider("DRIVING HOURS BEFORE A HOTEL", 7, 14, 0.5, preferences.getMaxDriveHoursBeforeHotel(), "h");

        return SettingsFormControls.createCard("SPEED & DRIVING HOURS",
                SettingsFormControls.createChoiceRow("CRUISING SPEED", speedPreference),
                customSpeeds,
                editSpeedLimit,
                hoursBeforeRest,
                hoursBeforeHotel,
                SettingsFormControls.createSaveRow(initializer, activeVehicle, () -> {
                    //Everything is checked before the first change, so a failed save changes nothing
                    srvVehicle.validateMaxSpeed(speedLimit.getText());
                    if (speedPreference.getValue() == DistancePreference.CUSTOM && minSpeed.getValue() > maxSpeed.getValue()) {
                        throw new ServiceException("The minimum speed is greater than the maximum speed.");
                    }

                    AppSessionNavigation navigation = AppSessionNavigation.getInstance();
                    navigation.setMaxSpeedLimit(StringUtils.parseDoubleOrDefault(speedLimit.getText(), navigation.getMaxSpeedLimit()));
                    speedLimit.clear();
                    speedLimit.setPromptText(getCurrentSpeedLimitText());

                    preferences.setDistancePreference(speedPreference.getValue());
                    if (speedPreference.getValue() == DistancePreference.CUSTOM) {
                        preferences.setCustomMinSpeed(minSpeed.getValue());
                        preferences.setCustomMaxSpeed(maxSpeed.getValue());
                    }
                    preferences.setMaxDriveHoursBeforeRest(hoursBeforeRest.getValue());
                    preferences.setMaxDriveHoursBeforeHotel(hoursBeforeHotel.getValue());
                    onRefreshRequired.run();
                }));
    }

    private String getCurrentSpeedLimitText() {
        return "Current: " + Math.round(AppSessionNavigation.getInstance().getMaxSpeedLimit());
    }

    private String getSpeedPreferenceText(DistancePreference preference) {
        return switch (preference) {
            case SHORT -> "SLOW (60 - 90 KM/H)";
            case MEDIUM -> "MEDIUM (80 - 110 KM/H)";
            case LONG -> "FAST (100 - 130 KM/H)";
            case CUSTOM -> "CUSTOM";
        };
    }
}
