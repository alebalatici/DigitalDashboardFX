package org.example.gui.components;

import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;
import org.example.gui.components.simulation_view_components.TerminalLogService;

/**
 * The picture behind the SIMULATION card: a few lines from the terminal of the simulation, slightly tilted and cut by the margins
 */
public class TerminalCardBackground {
    private static final double FONT_SIZE = 19;
    private static final double LINE_HEIGHT = 33;
    private static final double FIRST_LINE_Y = 248;
    private static final double TIME_X = 95;
    private static final double MESSAGE_X = 215;
    private static final double TILT_DEGREES = -7;
    private static final double CONTRAST = 0.75;

    private TerminalCardBackground() {}

    public static Pane create() {
        Group lines = new Group();
        addLine(lines, 0, "SYSTEM LOGS INITIALIZED. READY.", TerminalLogService.COLOR_INFO);
        addLine(lines, 1, "INITIALIZING ROUTE CALCULATION", TerminalLogService.COLOR_DEFAULT);
        addLine(lines, 2, "ROUTING CRITERION: MIN TIME", TerminalLogService.COLOR_DEFAULT);
        addLine(lines, 3, "RUNNING DIJKSTRA...", TerminalLogService.COLOR_INFO);
        addLine(lines, 4, "OPTIMAL PATH FOUND", TerminalLogService.COLOR_INFO);
        addLine(lines, 5, "PAUSED FOR 25 min  [======----]", TerminalLogService.COLOR_GAS_STATION);
        addLine(lines, 6, "JOURNEY COMPLETED", TerminalLogService.COLOR_SUCCESS);
        addLine(lines, 7, "", TerminalLogService.COLOR_INFO);

        Rectangle cursor = new Rectangle(MESSAGE_X, FIRST_LINE_Y + 7 * LINE_HEIGHT - FONT_SIZE + 4, 11, FONT_SIZE);
        cursor.setFill(Color.web(TerminalLogService.COLOR_INFO));
        lines.getChildren().add(cursor);

        lines.getTransforms().add(new Rotate(TILT_DEGREES, TIME_X, FIRST_LINE_Y));
        lines.setOpacity(CONTRAST);
        return new Pane(lines);
    }

    private static void addLine(Group lines, int index, String message, String color) {
        double y = FIRST_LINE_Y + index * LINE_HEIGHT;
        lines.getChildren().addAll(
                createText(String.format("[22:14:%02d]", 3 + index), TIME_X, y, TerminalLogService.COLOR_MUTED),
                createText(message, MESSAGE_X, y, color));
    }

    private static Text createText(String content, double x, double y, String color) {
        Text text = new Text(x, y, content);
        text.setFont(Font.font("Consolas", FONT_SIZE));
        text.setFill(Color.web(color));
        return text;
    }
}
