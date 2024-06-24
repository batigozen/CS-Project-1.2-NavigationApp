package net.group6.transitor.frontend.uielements.SocioArea;

import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import net.group6.transitor.frontend.handlers.EventHandler;

public class SocioAreaDot extends Group {
    private static final double DOT_RADIUS = 6;
    private static final double DOT_STROKE_WIDTH = 0;
    private static final double LABEL_OFFSET_X = 15;
    private static final double LABEL_OFFSET_Y = -20;
    
    private static double MIN_SCORE = 0;
    private static double MAX_SCORE = 100;

    private Pane detailPane;
    
    public SocioAreaDot(double x, double y, DetailPane pane, double score) {
        super();
        this.detailPane = pane;
        this.setLayoutX(x);
        this.setLayoutY(y);
        createDot(x, y, pane, score);
        EventHandler.initAreaDotEvent(this);
    }

    private void createDot(double posX, double posY, DetailPane pane, double score) {
        Circle circle = new Circle(DOT_RADIUS);
        circle.setFill(getColorForValue(score, MIN_SCORE, MAX_SCORE));
        circle.setStroke(javafx.scene.paint.Color.BLACK);
        circle.setStrokeWidth(DOT_STROKE_WIDTH);

        pane.setLayoutX(LABEL_OFFSET_X);
        pane.setLayoutY(LABEL_OFFSET_Y);
        pane.setVisible(false);
        this.getChildren().addAll(circle, pane);
    }

    private Color getColorForValue(double value, double min, double max) {
        value = Math.max(min, Math.min(max, value));

        double normalizedValue = (value - min) / (max - min);

        double red = Math.min(1.0, 2 * normalizedValue);
        double green = Math.min(1.0, 2 * (1.0 - normalizedValue));
        double blue = 0.0;

        return new Color(red, green, blue, 1.0);
    }

    public void hideDetailPane() {
        this.detailPane.setVisible(false);
    }
    public void showDetailPane() {
        this.detailPane.setVisible(true);
    }

    public static void setMaxScore(double maxScore) {
        MAX_SCORE = maxScore;
    }

    public static void setMinScore(double minScore) {
        MIN_SCORE = minScore;
    }
}
