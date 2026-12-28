package org.example.gui.components.settings_view_components;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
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
     * Side views with the front on the left, drawn with lines in a 400 x 150 box. The wheels have their center on y = 116.
     */
    private enum BodyType {
        SEDAN("M113.5 122 H272.5 A34 34 0 1 1 339.5 122 H374 Q386 121 388 110 L390 92 L389 74 Q388 66 380 64 L338 60 "
                + "C318 46 300 36 272 33 C240 29.5 205 30 184 36 C162 43 142 54 126 64 "
                + "C92 66 52 72 26 84 Q12 90 11 102 L11 112 Q12 121 24 122 H46.5 A34 34 0 1 1 113.5 122 Z",
                "M142 64 C158 52 174 44 192 40 C202 38 214 37.3 224 37 L228 62.5 Z "
                + "M230 37 C246 36.4 258 36.8 268 38.2 C288 41 304 49 318 60 L234 62.3 Z "
                + "M16 94 L42 84 Q48 86 44 92 L20 99 Z M390 78 L360 74 L365 86 L389 89 Z",
                "M126 66 C96 69 62 74 42 81 M46 86 C120 76 270 72 362 77 M136 107 C180 102 230 102 270 105 "
                + "M138 66 C131 84 133 104 140 117 M230 63 L233 117 M316 61 C316 70 312 77 306 81 M123 117 H263 "
                + "M293 43.5 L297 61 M150 63 L146 57 Q147 54 153 54 L161 56 L160 63 M204 79 H219 M284 78 H298 "
                + "M20 97 L41 89 M364 80 H389 M14 117 H40 M346 104 H388 M338 69 H347 V77 H338 Z M258 31.5 L268 26 L271 32.5",
                "M11 102 L23 101 L21 112 L12 112 M12 105.3 H22 M12 108.6 H21.5 M362 122 V126 H374 V122",
                80, 306, 27, 37.5),

        FASTBACK("M112.5 122 H275.5 A34 34 0 1 1 342.5 122 H374 Q386 121 387 110 L389 90 L391 73 Q391 67 384 65 "
                + "C356 50 322 33 276 30 C240 27.5 206 29 184 36 C162 43 142 54 126 65 "
                + "C92 67 54 73 28 85 Q13 92 12 104 L12 112 Q13 121 25 122 H45.5 A34 34 0 1 1 112.5 122 Z",
                "M142 65 C158 52 174 44 192 39.5 C202 37 214 36 226 35.5 L230 63.5 Z "
                + "M232 35.4 C252 34.6 270 35 284 37.5 C308 42 328 51 342 61 L236 63.4 Z "
                + "M17 95 L46 85 L50 88 L44 93 L20 100 Z M390 78 L360 74 L356 77 L366 85 L389 87 Z",
                "M126 67 C96 70 64 75 44 82 M50 87 C120 78 270 74 356 77 M138 107 C180 102 236 102 274 105 "
                + "M138 67 C131 84 133 104 140 117 M232 64 L235 117 M320 62 C319 71 315 77 309 81 M122 117 H266 "
                + "M306 42 L311 62 M300 34 C326 40 350 52 370 65 L384 68 M150 64 L146 58 Q147 55 153 55 L161 57 L160 64 "
                + "M206 80 H220 M286 79 H300 M22 97 L43 90 M366 80 H389 M15 116 H40 M348 105 H387 M341 69 H350 V77 H341 Z",
                "M12 103 L24 102 L22 112 L13 112 M13 106.3 H23 M13 109.3 H22.5 M362 122 V126 H374 V122",
                79, 309, 27, 37.5),

        SPORT("M112.5 122 H279.5 A35 35 0 1 1 348.5 122 H380 Q391 121 392 110 L394 88 Q394 78 386 75 L366 70 "
                + "C344 58 312 42 268 38.5 C236 36.5 208 38 186 45 C164 52 146 62 130 72 "
                + "C104 70 66 70 40 80 Q12 90 8 104 L8 112 Q9 121 22 122 H43.5 A35 35 0 1 1 112.5 122 Z",
                "M148 71 C163 60 178 52 196 48 C208 45.5 218 44.6 228 44.3 L234 69.5 Z "
                + "M234 44.2 C264 43.5 292 50 328 66.5 L240 69.3 Z "
                + "M14 97 L38 86 L46 87 L43 97 L18 103 Z M394 84 H350 L355 90 H393",
                "M130 74 C104 73 76 74 54 80 M116 90 C180 94 236 92 276 88 M248 79 C290 70 336 70 366 73 L388 79 "
                + "M143 73 C136 88 138 106 146 117 M236 70 L239 117 M320 67 C320 73 317 77 313 80 M118 90 H133 L129 101 H122 Z "
                + "M156 70 L152 64 Q153 61 159 61 L167 63 L166 70 M212 82 H227 M120 113 H274 M120 117.5 H274 "
                + "M24 95 H27 M33 91.5 H36 M25 99 H28 M34 96 H37 M8 116 H40 M20 107 L25 116 M352 112 H391 M360 122 L363 112 M372 122 L375 112 M362 66 L390 74",
                "M8 105 L20 104 L18 112 L8 112 M9 108.5 H19 M358 122 V126 H376 V122",
                78, 314, 29, 38.5),

        HATCHBACK("M131.5 122 H274.5 A34 34 0 1 1 341.5 122 H356 Q368 121 370 110 L373 92 L372 78 Q371 67 366 60 L349 35 L356 31 "
                + "C330 27 300 25.5 268 25.5 C240 25.5 220 27 204 31 C182 37 160 50 144 64 "
                + "C110 66 72 71 46 82 Q31 90 30 102 L30 112 Q31 121 43 122 H64.5 A34 34 0 1 1 131.5 122 Z",
                "M160 64 C175 51 190 42 208 36.5 C218 34 230 33 240 32.6 L244 62.5 Z "
                + "M246 32.5 C272 31.6 296 32 311 33.5 L321 60 L250 62.4 Z M317 34 L335 36.5 L347 58.5 L327 59.8 Z "
                + "M33 94 L58 84 Q65 86 61 92 L38 99 Z M372 76 L346 72 L352 87 L373 90 Z",
                "M144 66 C116 69 82 74 62 81 M65 86 C140 77 280 74 347 76 M156 107 C200 102 240 102 272 105 "
                + "M156 66 C149 84 151 104 158 117 M246 63 L249 117 M324 61 C323 70 316 77 308 81 M141 117 H265 "
                + "M168 63 L164 57 Q165 54 171 54 L179 56 L178 63 M220 79 H235 M286 78 H300 M340 104 H371 "
                + "M39 97 L58 89 M350 81 H373 M33 117 H58 M333 67 H341 V74 H333 Z M330 28.5 L340 33",
                "M30 102 L42 101 L40 112 L31 112 M31 105.3 H41 M31 108.6 H40.5 M346 122 V126 H357 V122",
                98, 308, 27, 37.5),

        CROSSOVER("M116.5 122 H287.5 A35 35 0 1 1 356.5 122 H374 Q384 121 385 110 L387 84 L384 72 L366 48 L356 26 L364 22 "
                + "C336 17 300 15 262 15.5 C232 16 212 18 196 23 C174 30 148 47 130 61 "
                + "L44 69 Q22 72 19 84 L16 104 Q16 121 28 122 H47.5 A35 35 0 1 1 116.5 122 Z",
                "M148 60 C164 46 182 34 202 28 C214 25 226 24 238 23.6 L242 58.5 Z "
                + "M244 23.5 C272 22.6 298 23 317 24.5 L329 57 L248 58.4 Z M323 25 L344 27.5 L358 54 L335 56.5 Z "
                + "M19 85 H48 V95 H17.5 Z M387 84 H360 V94 H386 Z",
                "M130 63 L58 70 M21 80 L130 74 L384 72 M150 109 L284 84 M150 109 H276 "
                + "M144 62 C138 82 140 104 148 117 M244 59 L247 117 M334 58 C334 68 329 75 323 80 M124 114 H280 M124 118 H280 "
                + "M156 59 L152 53 Q153 50 159 50 L167 52 L166 59 M218 81 H233 M296 79 H310 M17 108 H42 M362 108 H385 "
                + "M23 87.5 H28 V92.5 H23 Z M32 87.5 H37 V92.5 H32 Z M364 86.5 H369 V91.5 H364 Z M373 86.5 H378 V91.5 H373 Z M344 76 H353 V83 H344 Z M336 18.5 L352 26",
                "M17 98 H36 V106 H16 M17 102 H36 M362 122 V126 H373 V122",
                82, 322, 29, 39),

        SUV("M132 118 H276 A36 36 0 1 1 348 118 H368 Q379 117 380 106 L382 74 L378 56 L358 22 L365 18 "
                + "C340 12 300 10 262 10 C236 10 218 11 204 15 C184 21 162 38 148 54 "
                + "L56 60 Q36 62 33 76 L28 94 L27 108 Q28 117 40 118 H60 A36 36 0 1 1 132 118 Z",
                "M166 53 C178 40 192 28 210 22.5 C222 20 232 19.3 242 19 L245 51.5 Z "
                + "M248 19 H313 L323 50 L251 51.5 Z M319 19.3 L342 21 L358 47 L330 49.7 Z "
                + "M33 74 H60 L57 86 L30 88 Z M381 63 H368 V90 H381",
                "M148 56 L70 62 M60 71 L150 66 H380 M206 11 L216 4 H334 L344 12 M238 4 V10 M304 4 V10 "
                + "M160 55 C154 74 156 98 162 112 M248 52 L250 112 M328 51 C328 62 322 69 316 74 M138 104 H270 M138 109 H270 "
                + "M174 52 L170 45 Q171 42 177 42 L187 44 L186 52 M222 74 H237 M294 72 H309 M37 80 H46 L54 77 M46 80 L54 84 "
                + "M368 72 H381 M368 81 H381 M28 111 H52 M34 118 L39 111 M356 102 H380 M356 110 H379 M142 76 H155 V82 H142 Z M344 72 H353 V80 H344 Z",
                "M29 91 L46 90 L45 102 L28 103 M29 95 H45.5 M28.5 99 H45 M356 118 V123 H368 V118",
                96, 312, 29, 42);

        private final String outline;
        //The windows and the lights
        private final String contours;
        private final String details;
        //The grille and the exhaust, only for the vehicles with a combustion engine
        private final String combustionDetails;
        private final double frontWheelX;
        private final double rearWheelX;
        private final double wheelRadius;
        private final double archRadius;

        BodyType(String outline, String contours, String details, String combustionDetails, double frontWheelX, double rearWheelX, double wheelRadius, double archRadius) {
            this.outline = outline;
            this.contours = contours;
            this.details = details;
            this.combustionDetails = combustionDetails;
            this.frontWheelX = frontWheelX;
            this.rearWheelX = rearWheelX;
            this.wheelRadius = wheelRadius;
            this.archRadius = archRadius;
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
        boolean isElectric = vehicle.getEngineType() == Vehicle.EngineType.ELECTRIC;

        Group lineArt = new Group();
        addLines(lineArt, createPath(bodyType.outline), vehicle, null);
        addLines(lineArt, createPath(bodyType.contours), vehicle, "line-art-contour");
        addLines(lineArt, createPath(bodyType.details), vehicle, "line-art-detail");
        if (!isElectric) {
            addLines(lineArt, createPath(bodyType.combustionDetails), vehicle, "line-art-detail");
        }
        addWheel(lineArt, vehicle, bodyType, bodyType.frontWheelX, isElectric);
        addWheel(lineArt, vehicle, bodyType, bodyType.rearWheelX, isElectric);
        return lineArt;
    }

    /**
     * An electric vehicle has closed aerodynamic rims, the others have five double spokes
     */
    private void addWheel(Group lineArt, Vehicle vehicle, BodyType bodyType, double centerX, boolean isElectric) {
        double rimRadius = bodyType.wheelRadius - 7;

        addLines(lineArt, new Arc(centerX, WHEEL_CENTER_Y, bodyType.archRadius, bodyType.archRadius, 5, 170), vehicle, "line-art-detail");
        addLines(lineArt, new Circle(centerX, WHEEL_CENTER_Y, bodyType.wheelRadius), vehicle, null);
        addLines(lineArt, new Circle(centerX, WHEEL_CENTER_Y, rimRadius), vehicle, "line-art-contour");
        addLines(lineArt, new Circle(centerX, WHEEL_CENTER_Y, 3.5), vehicle, "line-art-detail");
        if (isElectric) {
            addLines(lineArt, new Circle(centerX, WHEEL_CENTER_Y, rimRadius * 0.45), vehicle, "line-art-detail");
        }

        for (int angle = 90; angle < 450; angle += 72) {
            if (isElectric) {
                addLines(lineArt, createSpoke(centerX, rimRadius * 0.45, angle, rimRadius, angle + 24), vehicle, "line-art-detail");
            }
            else {
                addLines(lineArt, createSpoke(centerX, 5, angle - 30, rimRadius, angle - 9), vehicle, "line-art-detail");
                addLines(lineArt, createSpoke(centerX, 5, angle + 30, rimRadius, angle + 9), vehicle, "line-art-detail");
            }
        }
    }

    private Line createSpoke(double centerX, double startRadius, double startAngle, double endRadius, double endAngle) {
        double start = Math.toRadians(startAngle);
        double end = Math.toRadians(endAngle);
        return new Line(centerX + startRadius * Math.cos(start), WHEEL_CENTER_Y - startRadius * Math.sin(start),
                centerX + endRadius * Math.cos(end), WHEEL_CENTER_Y - endRadius * Math.sin(end));
    }

    /**
     * @param weightStyleClass The class for thinner lines, or null for the main outline
     */
    private void addLines(Group lineArt, Shape shape, Vehicle vehicle, String weightStyleClass) {
        applyLineArtStyle(shape, vehicle.getEngineType());
        if (weightStyleClass != null) {
            shape.getStyleClass().add(weightStyleClass);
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
