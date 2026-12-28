package org.example.gui.views;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.example.gui.utils.Initializer;

import java.net.URL;

public class WelcomeView extends StackPane {
    private static final String TITLE = "WELCOME";
    private static final Duration TITLE_DELAY = Duration.millis(250);
    private static final Duration TITLE_DURATION = Duration.millis(1100);
    //The extra space between two letters when the title appears
    private static final double TITLE_TRACKING = 26;
    //Starts fast and settles slowly
    private static final Interpolator TITLE_EASING = Interpolator.SPLINE(0.16, 1, 0.3, 1);

    private final Runnable onStartJourney;

    private static MediaPlayer mediaPlayer;

    private final Initializer initializer = new Initializer();

    private Label timeLabel;
    private Label dateLabel;
    private Button startButton;

    private Timeline clock;
    private ParallelTransition titleAnimation;

    public WelcomeView(Runnable onStartJourney) {
        this.onStartJourney = onStartJourney;
        initializeWelcomeViewComponents();
    }

    /**
     * The letters start faded and spaced out, then come together. They are only translated, so the layout doesn't move.
     */
    private HBox initializeTitle() {
        HBox title = new HBox(2);
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Region.USE_PREF_SIZE);
        title.getStyleClass().add("title-glow");

        titleAnimation = new ParallelTransition();
        double middle = (TITLE.length() - 1) / 2.0;

        for (int i = 0; i < TITLE.length(); i++) {
            Text letter = new Text(TITLE.substring(i, i + 1));
            letter.getStyleClass().add("title-text");
            letter.setOpacity(0);
            title.getChildren().add(letter);

            TranslateTransition gather = new TranslateTransition(TITLE_DURATION, letter);
            gather.setFromX((i - middle) * TITLE_TRACKING);
            gather.setToX(0);
            gather.setInterpolator(TITLE_EASING);

            FadeTransition fadeIn = new FadeTransition(TITLE_DURATION.multiply(0.7), letter);
            fadeIn.setToValue(1);
            titleAnimation.getChildren().addAll(gather, fadeIn);
        }

        titleAnimation.setDelay(TITLE_DELAY);
        titleAnimation.play();
        return title;
    }

    /**
     * The whole scene is replaced after this screen, so everything that still runs is stopped here
     */
    private void stopResources() {
        titleAnimation.stop();
        clock.stop();
        mediaPlayer.dispose();
    }

    private void initializeWelcomeViewComponents() {
        setupVideoBackground();
        VBox contentBox = new VBox();
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setSpacing(18);

        timeLabel = new Label("00:00");
        timeLabel.getStyleClass().add("welcome-clock");

        dateLabel = new Label("SYSTEM INITIALIZATION");
        dateLabel.setStyle("-fx-font-family: 'Segoe UI', monospace; -fx-font-size: 20px; -fx-text-fill: #FF0055;");
        clock = initializer.initializeDateTimeLabels(timeLabel, dateLabel, "HH:mm");

        HBox title = initializeTitle();

        startButton = new Button("MENU");
        startButton.getStyleClass().add("welcome-menu-button");
        startButton.setOnAction(event -> {
            stopResources();
            onStartJourney.run();
        });

        contentBox.getChildren().addAll(title, timeLabel, startButton);
        this.getChildren().add(contentBox);
    }

    private void setupVideoBackground() {
        mediaPlayer = initializer.initializeMediaPlayer("/animations/welcome.mp4");
        MediaView mediaView = new MediaView(mediaPlayer);
        mediaView.fitWidthProperty().bind(widthProperty());
        mediaView.fitHeightProperty().bind(heightProperty());
        mediaView.setPreserveRatio(false);
        this.getChildren().add(mediaView);
    }
}