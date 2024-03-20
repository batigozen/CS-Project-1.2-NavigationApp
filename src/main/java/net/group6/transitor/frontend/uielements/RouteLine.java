package net.group6.transitor.frontend.uielements;

import java.awt.Color;

import javafx.scene.Group;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;

public class RouteLine extends Group {
    public RouteLine() {
        super();
        
    }

    private void createRoute(){

        // Circle startDot = createDot(longitude, latitude);
        // this.getChildren().add(startDot);


        // //foreach
        // Line line = createLine(longitude, latitude, nextLongitude, nextLatitude);
        // this.getChildren().add(line);

        // Circle endDot = createDot(longitude, latitude);
        // this.getChildren().add(endDot);
    }

    private Line createLine(double startLongitude, double startLatitude, double endLongitude, double endLatitude) {
        Line line = new Line();
        line.setStrokeWidth(10);
        line.setStrokeLineCap(StrokeLineCap.ROUND);

        return line;
    }

    private Circle createDot(double longitude, double latitude) {
        Circle circle = new Circle();
        circle.setFill(javafx.scene.paint.Color.WHITE);
        circle.setStroke(javafx.scene.paint.Color.BLACK);
        circle.setStrokeWidth(5);
        return circle;
    }

    
}
