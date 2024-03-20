package net.group6.transitor.frontend.uielements;

import java.awt.Color;

import javafx.scene.Group;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import net.group6.transitor.frontend.handlers.RouteColor;

public class RouteLine extends Group {
    public RouteLine() {
        super();
        createRoute();
    }

    private void createRoute(){

        Circle startDot = createDot(520, 550);

        // //foreach
        Line line = createLine(520, 550, 700, 400);
        this.getChildren().add(line);

        Circle endDot = createDot(700, 400);
        this.getChildren().addAll(startDot,endDot);
    }

    private Line createLine(double startX, double startY, double endX, double endY) {
        Line line = new Line(startX, startY, endX, endY);
        line.setStrokeWidth(8);
        line.setStroke(javafx.scene.paint.Color.web(RouteColor.RED));
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        return line;
    }

    private Circle createDot(double posX, double posY) {
        Circle circle = new Circle(10);
        circle.setFill(javafx.scene.paint.Color.WHITE);
        circle.setStroke(javafx.scene.paint.Color.BLACK);
        circle.setStrokeWidth(4);
        circle.setLayoutX(posX);
        circle.setLayoutY(posY);
        return circle;
    }

    
}
