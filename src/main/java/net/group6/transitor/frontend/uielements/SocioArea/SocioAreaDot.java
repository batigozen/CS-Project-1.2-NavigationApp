package net.group6.transitor.frontend.uielements.SocioArea;

import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import net.group6.transitor.frontend.handlers.EventHandler;

public class SocioAreaDot extends Group {
    private static final double DOT_RADIUS = 6;
    private static final double DOT_STROKE_WIDTH = 2.5;
    private static final double LABEL_OFFSET_X = 15;
    private static final double LABEL_OFFSET_Y = -20;
    private Pane detailPane;
    
    public SocioAreaDot(double x, double y, DetailPane pane) {
        super();
        this.detailPane = pane;
        this.setLayoutX(x);
        this.setLayoutY(y);
        createDot(x, y, pane);
        EventHandler.initAreaDotEvent(this);
    }

    private void createDot(double posX, double posY, DetailPane pane) {
        Circle circle = new Circle(DOT_RADIUS);
        circle.setFill(javafx.scene.paint.Color.WHITE);
        circle.setStroke(javafx.scene.paint.Color.BLACK);
        circle.setStrokeWidth(DOT_STROKE_WIDTH);

        pane.setLayoutX(LABEL_OFFSET_X);
        pane.setLayoutY(LABEL_OFFSET_Y);
        pane.setVisible(false);
        this.getChildren().addAll(circle, pane);
    }

    public void hideDetailPane() {
        this.detailPane.setVisible(false);
    }
    public void showDetailPane() {
        this.detailPane.setVisible(true);
    }
}
