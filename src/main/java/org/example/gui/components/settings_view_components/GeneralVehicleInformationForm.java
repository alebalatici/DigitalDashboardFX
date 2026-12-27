package org.example.gui.components.settings_view_components;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import org.example.core.Vehicle;
import org.example.gui.utils.ColorUtils;
import org.example.gui.utils.Initializer;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GeneralVehicleInformationForm {
    /**
     * Side views with the front on the left, drawn with lines in a 400 x 150 box. The wheels stand on y = 145.
     */
    private enum BodyType {
        SEDAN("M116 122 H288 A34 34 0 0 1 356 122 H382 Q393 121 393 108 L391 80 Q390 68 380 66 L344 60 C322 42 302 27 268 23 C236 19 204 20 182 25 C160 31 138 47 120 61 C84 65 42 71 22 82 Q9 89 9 106 Q9 121 22 122 H48 A34 34 0 0 1 116 122 Z",
                "M136 61 C152 47 168 37 188 32 C210 27 238 27 262 30 C284 34 302 46 316 60 Z M220 29 L226 60 M134 64 C128 84 130 102 138 115 H282 M226 60 L230 115 M316 62 C314 76 306 84 296 92 M28 84 C110 74 270 72 386 78 M240 80 H252 M198 80 H210 M13 94 L38 86 L42 93 L16 101 M392 84 L368 80 L372 89 L392 92 M10 110 H40", 82, 322),
        FASTBACK("M116 122 H290 A34 34 0 0 1 358 122 H380 Q391 121 392 108 L392 78 Q391 68 382 64 C350 48 316 24 264 20 C232 18 204 20 182 27 C160 34 140 48 120 62 C84 66 44 74 24 86 Q10 94 10 106 Q10 121 24 122 H48 A34 34 0 0 1 116 122 Z",
                "M136 62 C154 48 170 38 190 33 C212 27 240 26 262 28 C292 31 318 44 338 58 L322 62 Z M222 29 L228 62 M134 66 C128 86 130 102 138 115 H284 M228 62 L232 115 M322 64 C318 78 310 86 300 93 M30 88 C110 78 270 74 388 76 M242 82 H254 M200 82 H212 M16 96 L44 88 L40 97 L18 102 M392 80 L364 76 L370 84 L392 88", 82, 324),
        SPORT("M118 122 H286 A35 35 0 0 1 356 122 H380 Q391 120 391 108 L390 82 Q389 74 380 71 C346 56 312 37 262 33 C230 31 204 33 184 40 C162 48 146 60 128 71 C92 71 48 76 26 90 Q10 99 10 109 Q11 121 24 122 H48 A35 35 0 0 1 118 122 Z",
                "M144 71 C160 58 174 50 192 45 C214 39 240 38 260 41 C288 44 310 54 328 67 Z M224 41 L232 70 M142 74 C136 90 138 104 146 116 H280 M232 70 L238 116 M326 69 C320 82 312 88 302 94 M34 90 C60 80 96 80 128 84 C200 88 270 74 386 80 M246 86 H258 M18 100 L42 90 L44 97 L22 105 M390 86 H330", 83, 321),
        HATCHBACK("M118 122 H284 A34 34 0 0 1 352 122 H368 Q379 121 380 108 L378 82 Q376 66 366 54 C356 38 344 25 326 21 C288 15 222 15 190 21 C166 27 146 45 128 61 C92 65 54 71 34 82 Q21 89 21 106 Q21 121 34 122 H50 A34 34 0 0 1 118 122 Z",
                "M144 61 C160 45 176 34 196 29 C222 24 276 24 300 27 C316 31 326 44 334 58 Z M232 26 L236 60 M306 28 L318 58 M142 64 C136 84 138 102 146 115 H278 M236 60 L240 115 M334 60 C332 74 322 84 308 92 M40 85 C120 75 270 72 374 76 M252 80 H264 M208 80 H220 M25 94 L50 86 L54 94 L28 101 M378 76 L356 72 L358 86 L379 88", 84, 318),
        CROSSOVER("M116 122 H292 A35 35 0 0 1 362 122 H378 Q389 121 389 108 L387 80 L374 62 C364 42 352 24 336 18 C296 10 226 10 192 16 C166 22 144 42 124 58 L38 68 Q18 72 16 86 L14 108 Q15 121 26 122 H46 A35 35 0 0 1 116 122 Z",
                "M142 58 C160 41 176 29 198 24 C226 18 290 18 316 22 C332 28 342 44 350 58 Z M234 21 L238 58 M322 24 L336 58 M140 62 C134 84 136 102 144 115 H286 M238 58 L242 115 M350 60 C346 76 336 84 322 90 M20 82 L140 74 H380 M150 108 L280 86 M254 78 H266 M210 78 H222 M18 78 H44 V88 H17 M382 74 H362 V84 H386", 81, 327),
        SUV("M118 118 H286 A36 36 0 0 1 358 118 H374 Q385 117 385 105 L383 68 Q382 56 374 50 L356 18 Q352 11 340 10 C296 5 226 5 194 10 C172 15 150 36 134 52 L46 60 Q24 63 22 78 L19 104 Q19 117 30 118 H46 A36 36 0 0 1 118 118 Z",
                "M150 52 C166 36 182 23 200 19 C228 15 294 15 330 19 L346 52 Z M236 17 V52 M306 17 L312 52 M190 5 H340 M204 5 V9 M326 5 V9 M148 56 C142 78 144 96 152 111 H280 M236 52 L240 111 M314 54 V76 L300 90 M26 72 L148 66 H380 M252 70 H266 M206 70 H220 M23 72 L50 68 V82 L21 84 M383 62 H368 V84 H384 M20 100 H44 M40 110 A42 42 0 0 1 124 110 M280 110 A42 42 0 0 1 364 110", 82, 322);

        private final String outline;
        private final String details;
        private final double frontWheelX;
        private final double rearWheelX;

        BodyType(String outline, String details, double frontWheelX, double rearWheelX) {
            this.outline = outline;
            this.details = details;
            this.frontWheelX = frontWheelX;
            this.rearWheelX = rearWheelX;
        }

        /**
         * The data has no body type, so the model decides; an unknown model gets the drawing of its engine type
         */
        private static BodyType of(Vehicle vehicle) {
            String model = vehicle.getModel().toLowerCase(Locale.ROOT);
            for (Map.Entry<String, BodyType> entry : MODEL_BODY_TYPES.entrySet()) {
                if (model.startsWith(entry.getKey())) {
                    return entry.getValue();
                }
            }

            return switch (vehicle.getEngineType()) {
                case ELECTRIC -> FASTBACK;
                case ICE_GASOLINE -> HATCHBACK;
                case ICE_DIESEL -> SEDAN;
            };
        }
    }

    //The beginning of the model name, in lower case
    private static final Map<String, BodyType> MODEL_BODY_TYPES = Map.of(
            "duster", BodyType.SUV,
            "rav4", BodyType.SUV,
            "ioniq 5", BodyType.CROSSOVER,
            "golf", BodyType.HATCHBACK,
            "focus", BodyType.HATCHBACK,
            "a4", BodyType.SEDAN,
            "octavia", BodyType.FASTBACK,
            "model 3", BodyType.FASTBACK,
            "i4", BodyType.FASTBACK,
            "taycan", BodyType.SPORT
    );

    private static final double WHEEL_CENTER_Y = 116;
    private static final double WHEEL_RADIUS = 29;


    Initializer initializer;
    public GeneralVehicleInformationForm(Initializer initializer) {
        this.initializer = initializer;
    }

    public VBox initializeGeneralVehicleInformation(Vehicle activeVehicle) {
        VBox carInformation = new VBox(15);

        HBox cardHeader = new HBox();
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        Label cardTitle = new Label("ACTIVE VEHICLE");
        cardTitle.getStyleClass().add("card-section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label engineType = new Label(activeVehicle.getStringEngineType());
        ColorUtils.updateBadgeColor(engineType, activeVehicle.getEngineType(), "badge", List.of("badge-electric", "badge-gasoline", "badge-diesel"));


        Label vehicleName = new Label(activeVehicle.getBrand() + " " + activeVehicle.getModel());
        vehicleName.getStyleClass().add("vehicle-main-name");

        GridPane statsGrid = initializeCarInformationTable(activeVehicle);
        cardHeader.getChildren().addAll(cardTitle, spacer, engineType);
        carInformation.getChildren().addAll(cardHeader, vehicleName, statsGrid);
        return carInformation;
    }

    /**
     * The side view of the vehicle, in the color of its engine type
     */
    public Group createVehicleLineArt(Vehicle vehicle) {
        BodyType bodyType = BodyType.of(vehicle);

        Group lineArt = new Group();
        addLines(lineArt, createPath(bodyType.outline), vehicle, false);
        addLines(lineArt, createPath(bodyType.details), vehicle, true);
        for (double wheelX : new double[]{bodyType.frontWheelX, bodyType.rearWheelX}) {
            addLines(lineArt, new Circle(wheelX, WHEEL_CENTER_Y, WHEEL_RADIUS), vehicle, false);
            addLines(lineArt, new Circle(wheelX, WHEEL_CENTER_Y, WHEEL_RADIUS - 9), vehicle, true);
            addLines(lineArt, new Circle(wheelX, WHEEL_CENTER_Y, 4), vehicle, true);
        }
        return lineArt;
    }

    private void addLines(Group lineArt, Shape shape, Vehicle vehicle, boolean isDetail) {
        applyLineArtStyle(shape, vehicle.getEngineType());
        if (isDetail) {
            shape.getStyleClass().add("line-art-detail");
        }
        lineArt.getChildren().add(shape);
    }

    private SVGPath createPath(String content) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        return path;
    }

    public static void applyLineArtStyle(Shape shape, Vehicle.EngineType engineType) {
        shape.getStyleClass().addAll("line-art", switch (engineType) {
            case ELECTRIC -> "line-art-electric";
            case ICE_GASOLINE -> "line-art-gasoline";
            case ICE_DIESEL -> "line-art-diesel";
        });
    }

    private GridPane initializeCarInformationTable(Vehicle vehicle) {
        GridPane carInformation = new GridPane();
        carInformation.setHgap(20);
        carInformation.setVgap(20);

        carInformation.add(initializer.createStatItem("YEAR", String.valueOf(vehicle.getReleaseYear()), "stat-label", "stat-value"), 0, 0);
        carInformation.add(initializer.createStatItem("TOTAL KM", vehicle.getTotalKilometres() + " km", "stat-label", "stat-value"), 1, 0);
        boolean isElectric = vehicle.getEngineType() == Vehicle.EngineType.ELECTRIC;
        carInformation.add(initializer.createStatItem(isElectric ? "BATTERY CAPACITY" : "FUEL CAPACITY", vehicle.getFuelCapacity() + (isElectric ? " kWh" : " L"), "stat-label", "stat-value"), 2, 0);
        return carInformation;
    }

    /*
    private VBox createStatItem(String infoLabel, String infoValue) {
        VBox box = new VBox(5);
        Label label = new Label(infoLabel);
        label.getStyleClass().add("stat-label");

        Label value = new Label(infoValue);
        value.getStyleClass().add("stat-value");

        box.getChildren().addAll(label, value);
        return box;
    }*/
}
