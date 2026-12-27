package org.example.gui.views;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.example.gui.utils.Initializer;

import java.net.URL;

public class WelcomeView extends StackPane {
    private static final String TITLE = "WELCOME";
    private static final double TYPING_START_MILLIS = 500;
    private static final double TYPING_LETTER_MILLIS = 160;

    private final Runnable onStartJourney;

    private static MediaPlayer mediaPlayer;

    private final Initializer initializer = new Initializer();

    private Label timeLabel;
    private Label dateLabel;
    private Text titleText;
    private Button startButton;

    private Timeline clock;
    private Timeline typingAnimation;
    private FadeTransition cursorAnimation;

    public WelcomeView(Runnable onStartJourney) {
        this.onStartJourney = onStartJourney;
        initializeWelcomeViewComponents();
    }

    /**
     * The title appears letter by letter, once. An invisible copy of the full title keeps its place,
     * so the layout doesn't move while typing.
     */
    private StackPane initializeTypewriterTitle() {
        Text fullTitle = new Text(TITLE);
        fullTitle.getStyleClass().add("title-text");
        fullTitle.setVisible(false);

        titleText = new Text();
        titleText.getStyleClass().add("title-text");

        Rectangle cursor = new Rectangle(4, 72);
        cursor.getStyleClass().add("title-cursor");

        HBox typedTitle = new HBox(8);
        typedTitle.setAlignment(Pos.CENTER_LEFT);
        typedTitle.getChildren().addAll(titleText, cursor);

        StackPane titlePane = new StackPane(fullTitle, typedTitle);
        titlePane.setAlignment(Pos.CENTER_LEFT);
        titlePane.setMaxWidth(Region.USE_PREF_SIZE);

        typingAnimation = new Timeline();
        for (int i = 1; i <= TITLE.length(); i++) {
            String typedText = TITLE.substring(0, i);
            typingAnimation.getKeyFrames().add(new KeyFrame(Duration.millis(TYPING_START_MILLIS + i * TYPING_LETTER_MILLIS), event -> titleText.setText(typedText)));
        }

        //The cursor blinks a few times after the last letter, then stays hidden
        cursorAnimation = new FadeTransition(Duration.millis(450), cursor);
        cursorAnimation.setFromValue(1);
        cursorAnimation.setToValue(0);
        cursorAnimation.setAutoReverse(true);
        cursorAnimation.setCycleCount(5);

        typingAnimation.setOnFinished(event -> cursorAnimation.play());
        typingAnimation.play();
        return titlePane;
    }

    /**
     * The whole scene is replaced after this screen, so everything that still runs is stopped here
     */
    private void stopResources() {
        typingAnimation.stop();
        cursorAnimation.stop();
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

        StackPane titlePane = initializeTypewriterTitle();

        startButton = new Button("MENU");
        startButton.getStyleClass().add("primary-button");
        startButton.setOnAction(event -> {
            stopResources();
            onStartJourney.run();
        });

        contentBox.getChildren().addAll(titlePane, timeLabel, startButton);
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