package org.example.gui.components.simulation_view_components;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TerminalLogService
{
    private final VBox terminalLogContainer;
    private final ScrollPane terminalScrollPane;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter JOURNEY_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM HH:mm");

    private static final String PREFIX_SYSTEM = " ";
    private static final String PREFIX_EVENT = ">";
    private static final String PREFIX_PAUSE = "│";

    private static final String SPINNER_FRAMES = "|/-\\";
    private static final int PAUSE_BAR_LENGTH = 10;

    public static final String COLOR_INFO = "#00F0FF";
    public static final String COLOR_SUCCESS = "#00FF66";
    public static final String COLOR_ERROR = "#FF9900";
    public static final String COLOR_DEFAULT = "#FF0055";
    public static final String COLOR_MUTED = "#A0A5B5";
    public static final String COLOR_GAS_STATION = "#4C9A6A";
    public static final String COLOR_HOTEL = "#B794F6";
    public static final String COLOR_RESTAURANT = "#E8C468";

    //The line of the stop in progress, null when the vehicle is not stopped
    private Label activePauseLine;
    private String activePauseText;

    public TerminalLogService(VBox terminalLogContainer, ScrollPane terminalScrollPane) {
        this.terminalLogContainer = terminalLogContainer;
        this.terminalScrollPane = terminalScrollPane;

        this.terminalLogContainer.setSpacing(1);

        this.terminalLogContainer.heightProperty().addListener((observable, oldValue, newValue) -> {
            this.terminalScrollPane.setVvalue(1.0);
        });
    }

    private Label addLogLine(String time, String prefix, String message, String colorHex, boolean isCritical) {
        //The padding gives both time formats the same width, so the messages start in the same column
        Label timeLabel = new Label(String.format("%-14s", "[" + time + "]"));
        timeLabel.getStyleClass().addAll("terminal-log-line", "terminal-log-time");
        timeLabel.setMinWidth(Region.USE_PREF_SIZE);

        Label prefixLabel = new Label(prefix);
        prefixLabel.getStyleClass().add("terminal-log-line");
        prefixLabel.setStyle("-fx-text-fill: " + colorHex + ";");
        prefixLabel.setMinWidth(Region.USE_PREF_SIZE);

        Label logLine = new Label(message);
        logLine.getStyleClass().add("terminal-log-line");
        if (isCritical) {
            logLine.getStyleClass().add("terminal-log-critical");
        }
        logLine.setStyle("-fx-text-fill: " + colorHex + ";");
        logLine.setWrapText(true);
        //Without this, a long line is cut with "..." instead of being wrapped
        logLine.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(logLine, Priority.ALWAYS);

        HBox row = new HBox(8);
        row.setAlignment(Pos.BASELINE_LEFT);
        row.setMinHeight(Region.USE_PREF_SIZE);
        row.getChildren().addAll(timeLabel, prefixLabel, logLine);
        terminalLogContainer.getChildren().add(row);
        return logLine;
    }

    public void log(String message, String colorHex) {
        Platform.runLater(() -> addLogLine(LocalDateTime.now().format(TIME_FORMATTER), PREFIX_SYSTEM, message, colorHex, false));
    }

    public void logCritical(String message, String colorHex) {
        Platform.runLater(() -> addLogLine(LocalDateTime.now().format(TIME_FORMATTER), PREFIX_SYSTEM, message, colorHex, true));
    }

    public void logSimulatedEvent(LocalDateTime journeyTime, String message, String colorHex) {
        logSimulatedEvent(journeyTime, message, colorHex, false);
    }

    /**
     * A simulated event that stands out (larger text)
     */
    public void logCriticalEvent(LocalDateTime journeyTime, String message, String colorHex) {
        logSimulatedEvent(journeyTime, message, colorHex, true);
    }

    private void logSimulatedEvent(LocalDateTime journeyTime, String message, String colorHex, boolean isCritical) {
        Platform.runLater(() -> addLogLine(formatJourneyTime(journeyTime), PREFIX_EVENT, message, colorHex, isCritical));
    }

    private String formatJourneyTime(LocalDateTime journeyTime) {
        return journeyTime != null ? journeyTime.format(JOURNEY_TIME_FORMATTER) : "UNKNOWN";
    }

    /**
     * Adds the line of a stop. The same line is then changed by updatePause, until endPause is called
     */
    public void logPause(LocalDateTime journeyTime, double stopMinutes, String colorHex) {
        Platform.runLater(() -> {
            activePauseText = "PAUSED FOR " + formatPauseDuration(stopMinutes);
            activePauseLine = addLogLine(formatJourneyTime(journeyTime), PREFIX_PAUSE, activePauseText, colorHex, false);
        });
    }

    /**
     * Minutes for a stop shorter than an hour, hours otherwise
     */
    static String formatPauseDuration(double stopMinutes) {
        long minutes = Math.round(stopMinutes);
        if (minutes < 60) {
            return Math.max(1, minutes) + " min";
        }
        return String.format(Locale.ROOT, "%.1f h", stopMinutes / 60);
    }

    /**
     * Redraws the progress bar and the spinner of the stop in progress. Must be called on the JavaFX thread
     * @param progress How much of the stop has passed (0 - 1)
     * @param spinnerFrame The number of the spinner's frame, in ascending order
     */
    public void updatePause(double progress, int spinnerFrame) {
        if (activePauseLine != null) {
            //The label is laid out again only when the text is different
            activePauseLine.setText(activePauseText + "  " + getPauseBar(progress) + " " + SPINNER_FRAMES.charAt(spinnerFrame % SPINNER_FRAMES.length()));
        }
    }

    /**
     * Leaves the line of the stop in its final form: a full bar, or no bar if the stop was interrupted
     */
    public void endPause(boolean isCompleted) {
        //Queued like logPause, so it can't run before the line exists
        Platform.runLater(() -> {
            if (activePauseLine != null) {
                activePauseLine.setText(isCompleted ? activePauseText + "  " + getPauseBar(1) : activePauseText);
                activePauseLine = null;
            }
        });
    }

    static String getPauseBar(double progress) {
        int filled = (int) Math.round(Math.max(0, Math.min(1, progress)) * PAUSE_BAR_LENGTH);
        return "[" + "=".repeat(filled) + "-".repeat(PAUSE_BAR_LENGTH - filled) + "]";
    }

    public void clear() {
        Platform.runLater(() -> {
            terminalLogContainer.getChildren().clear();
            activePauseLine = null;
        });
    }
}