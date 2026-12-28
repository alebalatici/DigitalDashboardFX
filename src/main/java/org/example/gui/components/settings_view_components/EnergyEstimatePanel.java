package org.example.gui.components.settings_view_components;

import javafx.scene.layout.GridPane;
import org.example.calculations.CalculationsService;
import org.example.calculations.EnergyModel;
import org.example.core.Vehicle;
import org.example.gui.utils.Initializer;
import org.example.session.AppSessionNavigation;

import java.util.Locale;

/**
 * The effect of the saved settings, calculated with the same model as the route, without traffic
 */
public class EnergyEstimatePanel extends GridPane {
    public EnergyEstimatePanel(Initializer initializer, Vehicle vehicle) {
        setHgap(20);
        setVgap(20);

        boolean isElectric = vehicle.getEngineType() == Vehicle.EngineType.ELECTRIC;
        double speed = Math.min(CalculationsService.getDefaultSpeed(0.5), AppSessionNavigation.getInstance().getMaxSpeedLimit());

        String consumption = String.format(Locale.ROOT, "%.1f %s", EnergyModel.getConsumptionPer100Km(vehicle, speed), isElectric ? "kWh/100 km" : "L/100 km");
        add(initializer.createStatItem("CONSUMPTION AT " + Math.round(speed) + " KM/H", consumption, "stat-label", "stat-value"), 0, 0);
        add(initializer.createStatItem(isElectric ? "RANGE (FULL BATTERY)" : "RANGE (FULL TANK)", Math.round(EnergyModel.getRangeKm(vehicle, speed)) + " km", "stat-label", "stat-value"), 1, 0);

        if (isElectric) {
            add(initializer.createStatItem("USABLE CAPACITY", String.format(Locale.ROOT, "%.1f kWh", vehicle.getUsableCapacity()), "stat-label", "stat-value"), 2, 0);
            add(initializer.createStatItem("CHARGING POWER", Math.round(EnergyModel.getChargingPowerFactor() * 100) + "%", "stat-label", "stat-value"), 3, 0);
        }
    }
}
