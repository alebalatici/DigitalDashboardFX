package org.example.gui.components.settings_view_components;

import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import org.example.calculations.RoofLoad;
import org.example.core.Vehicle;
import org.example.gui.utils.Initializer;
import org.example.session.AppSessionTripConditions;

/**
 * The load of the vehicle and the environment, which change the consumption and the charging through EnergyModel
 */
public class TripConditionsForm {
    private final Initializer initializer;
    private final Runnable onRefreshRequired;

    public TripConditionsForm(Initializer initializer, Runnable onRefreshRequired) {
        this.initializer = initializer;
        this.onRefreshRequired = onRefreshRequired;
    }

    public VBox initializeTripConditionsCard(Vehicle activeVehicle) {
        AppSessionTripConditions conditions = AppSessionTripConditions.getInstance();

        ParameterSlider extraLoad = new ParameterSlider("PASSENGERS & LUGGAGE", 0, 500, 10, conditions.getExtraLoadKg(), "kg");
        ComboBox<RoofLoad> roofLoad = SettingsFormControls.createComboBox(RoofLoad.values(), conditions.getRoofLoad(), this::getRoofLoadText);
        ParameterSlider tyrePressure = new ParameterSlider("TYRE PRESSURE (OF THE RECOMMENDED ONE)", 60, 120, 5, conditions.getTyrePressurePercent(), "%");
        ParameterSlider temperature = new ParameterSlider("OUTSIDE TEMPERATURE", -20, 45, 1, conditions.getAmbientTemperature(), "°C");

        return SettingsFormControls.createCard("LOAD & ENVIRONMENT",
                extraLoad,
                SettingsFormControls.createChoiceRow("ROOF LOAD", roofLoad),
                tyrePressure,
                temperature,
                SettingsFormControls.createSaveRow(initializer, activeVehicle, () -> {
                    conditions.setExtraLoadKg(extraLoad.getValue());
                    conditions.setRoofLoad(roofLoad.getValue());
                    conditions.setTyrePressurePercent(tyrePressure.getValue());
                    conditions.setAmbientTemperature(temperature.getValue());
                    onRefreshRequired.run();
                }));
    }

    private String getRoofLoadText(RoofLoad roofLoad) {
        String name = roofLoad.name().replace('_', ' ');
        return roofLoad == RoofLoad.NONE ? name : name + " (+" + Math.round(roofLoad.getAddedDrag() * 100) + "% DRAG)";
    }
}
