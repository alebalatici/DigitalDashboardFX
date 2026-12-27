package org.example.gui.components.navigation_view_components;

import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.algorithms.PathResult;
import org.example.algorithms.RouteOptions;
import org.example.calculations.Edge;
import org.example.calculations.RoutingCriterion;
import org.example.gui.components.simulation_view_components.RouteAnimationManager;

import java.util.function.Consumer;

/**
 * The panel over the bottom of the navigation map: a message and a card for each routing criterion
 */
public class RoutesPanel extends VBox {
    private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");

    private static final double SIDE_PADDING = 20;
    private static final double CARD_GAP = 10;
    //A card is never narrower than its text; when three of them don't fit in a row, they continue on the next one
    private static final double CARD_MIN_WIDTH = 170;
    private static final double CARD_MAX_WIDTH = 260;
    private static final double MESSAGE_MIN_WIDTH = 300;

    private final Consumer<RoutingCriterion> onRouteSelected;

    private final Label messageLabel = new Label();
    private final FlowPane cardsBox = new FlowPane(CARD_GAP, CARD_GAP);

    public RoutesPanel(Consumer<RoutingCriterion> onRouteSelected) {
        super(10);
        this.onRouteSelected = onRouteSelected;
        this.setPadding(new Insets(12, SIDE_PADDING, 15, SIDE_PADDING));
        this.getStyleClass().add("routes-panel");
        this.setMinHeight(Region.USE_PREF_SIZE);
        this.setMaxHeight(Region.USE_PREF_SIZE);

        messageLabel.setWrapText(true);
        messageLabel.setMinHeight(Region.USE_PREF_SIZE);
        //The message has a row of its own, so it can use the whole width of the panel
        messageLabel.setMinWidth(MESSAGE_MIN_WIDTH);
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        this.getChildren().addAll(messageLabel, cardsBox);
    }

    public static String getCriterionName(RoutingCriterion criterion) {
        return criterion.name().replace('_', ' ');
    }

    /**
     * Shows only a message, without routes
     */
    public void showMessage(String message, boolean isWarning) {
        cardsBox.getChildren().clear();
        setNodeVisible(cardsBox, false);
        setMessage(message, isWarning);
    }

    /**
     * @param selected The active criterion, or null if there is no route at all
     * @param message The text above the cards
     */
    public void showRoutes(RouteOptions options, RoutingCriterion selected, String message, boolean isWarning) {
        cardsBox.getChildren().clear();
        for (RoutingCriterion criterion : RouteOptions.CRITERIA) {
            Button card = createCard(options, criterion);
            card.pseudoClassStateChanged(ACTIVE, criterion == selected);
            cardsBox.getChildren().add(card);
        }
        setNodeVisible(cardsBox, true);
        setMessage(message, isWarning);
    }

    private Button createCard(RouteOptions options, RoutingCriterion criterion) {
        Label title = new Label(getCriterionName(criterion));
        title.getStyleClass().add("route-card-title");

        Label value = new Label();
        value.getStyleClass().add("route-card-value");

        Label details = new Label();
        details.getStyleClass().add("route-card-details");

        PathResult route = options.getRoute(criterion);
        if (route == null) {
            value.setText("NO ROUTE");
            details.setText("UNAVAILABLE");
        }
        else {
            long totalMinutes = Math.round(route.getTotalHours() * 60);
            value.setText(totalMinutes / 60 + " H " + totalMinutes % 60 + " MIN");

            long stops = countStops(route);
            details.setText(Math.round(route.getTotalKm()) + " KM, " + stops + (stops == 1 ? " STOP" : " STOPS"));

            RoutingCriterion sameAs = options.getSameAs(criterion);
            if (sameAs != null) {
                details.setText("SAME AS " + getCriterionName(sameAs));
                details.getStyleClass().add("route-card-badge");
            }
        }

        VBox content = new VBox(3, title, value, details);
        content.setAlignment(Pos.CENTER_LEFT);

        Button card = new Button();
        card.setGraphic(content);
        card.getStyleClass().add("route-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMinWidth(CARD_MIN_WIDTH);
        card.setMaxWidth(CARD_MAX_WIDTH);
        card.prefWidthProperty().bind(Bindings.createDoubleBinding(this::getCardWidth, this.widthProperty()));
        card.setDisable(route == null);
        card.setOnAction(event -> onRouteSelected.accept(criterion));
        return card;
    }

    /**
     * A third of the row, within the limits
     */
    private double getCardWidth() {
        int cardsCount = RouteOptions.CRITERIA.size();
        double rowWidth = this.getWidth() - 2 * SIDE_PADDING - (cardsCount - 1) * CARD_GAP;
        return Math.max(CARD_MIN_WIDTH, Math.min(CARD_MAX_WIDTH, Math.floor(rowWidth / cardsCount)));
    }

    private long countStops(PathResult route) {
        return route.getPath().stream().filter((Edge edge) -> RouteAnimationManager.getStopMinutes(edge, route.getArrivalTimes()) > 0).count();
    }

    private void setMessage(String message, boolean isWarning) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().removeAll("routes-message", "routes-warning");
        messageLabel.getStyleClass().add(isWarning ? "routes-warning" : "routes-message");
    }

    private void setNodeVisible(Region node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}
