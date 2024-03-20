package net.group6.transitor.frontend.uielements;

import javafx.scene.Group;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.handlers.CoordinateTranslator;
import net.group6.transitor.frontend.handlers.RouteColor;

public class RouteLine extends Group {
    private Route route;
    private MapView map;
    private CoordinateTranslator trans;

    public RouteLine(Route route, MapView map){
        super();
        this.route = route;
        this.map = map;
        this.trans = new CoordinateTranslator(map);
        createRoute();
    }

    private void createRoute(){

        Coordinate start = route.getFirst();
        Circle startDot = createDot(trans.getXPosition(start), trans.getYPosition(start));

        for (Coordinate coordinate : route) {
            Line line = createLine(trans.getXPosition(start), trans.getYPosition(start), trans.getXPosition(coordinate), trans.getYPosition(coordinate));
            this.getChildren().add(line);
            start = coordinate;
        }
        
        Coordinate end = route.getLast();
        Circle endDot = createDot(trans.getXPosition(end), trans.getYPosition(end));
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
