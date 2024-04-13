package net.group6.transitor.frontend.uielements;

import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.backend.models.TransportationType;
import net.group6.transitor.frontend.handlers.CoordinateTranslator;
import net.group6.transitor.frontend.handlers.RouteColor;

/**
 * Display a route line on the map
 * 
 * @attribute route The route to display
 * @attribute trans The coordinate translator
 * 
 * @see Route
 * @see CoordinateTranslator
 * @see Group
 */
public class RouteLine extends Group {
    private Route route;
    private CoordinateTranslator trans;
    private boolean dashed;

    /**
     * Create a new RouteLine instance
     * 
     * @param route The route to display
     * @param trans The coordinate translator
     */
    public RouteLine(Route route, CoordinateTranslator trans) {
        super();
        this.route = route;
        this.trans = trans;
        this.dashed = (route.getType() == TransportationType.WALK);
        createRoute();
    }

    /**
     * Draw out the full route on the map
     */
    private void createRoute() {

        Coordinate start = route.getFirst();

        PostCode from = route.getFromCode();
        PostCode to = route.getToCode();
        
        Group startDot = createDot(trans.getXPosition(start), trans.getYPosition(start), from.getPostalCode());

        for (Coordinate coordinate : route) {
            Line line = createLine(trans.getXPosition(start), trans.getYPosition(start), trans.getXPosition(coordinate),
                    trans.getYPosition(coordinate));
            this.getChildren().add(line);
            start = coordinate;
            System.out.println(trans.getXPosition(start));
        }

        Coordinate end = route.getLast();
        Group endDot = createDot(trans.getXPosition(end), trans.getYPosition(end), to.getPostalCode());
        this.getChildren().addAll(startDot, endDot);
    }

    /**
     * Create a line between two points
     * 
     * @param startX The x position of the start point
     * @param startY The y position of the start point
     * @param endX   The x position of the end point
     * @param endY   The y position of the end point
     * @return The line
     */
    private Line createLine(double startX, double startY, double endX, double endY) {
        Line line = new Line(startX, startY, endX, endY);
        line.setStrokeWidth(6);
        line.setStroke(javafx.scene.paint.Color.web(RouteColor.getColorByID(route.getId())));
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        if (dashed) line.getStrokeDashArray().addAll(7d);
        
        return line;
    }

    /**
     * Create a dot at a given position
     * 
     * @param posX The x position of the dot
     * @param posY The y position of the dot
     * @return The dot
     */
    private Group createDot(double posX, double posY, String text) {
        Group group = new Group();
        Pane label = createLabel(text);

        Circle circle = new Circle(7);
        circle.setFill(javafx.scene.paint.Color.WHITE);
        circle.setStroke(javafx.scene.paint.Color.BLACK);
        circle.setStrokeWidth(3);

        label.setLayoutX(-57);
        label.setLayoutY(-9);

        group.setLayoutX(posX);
        group.setLayoutY(posY);
        group.getChildren().addAll(circle, label);
        return group;
    }

    private Pane createLabel(String text){
        Label label = new Label();
        Pane pane = new Pane();
        
        pane.setStyle("-fx-background-color: ffffffcb; -fx-background-radius: 3px;");
        pane.setPrefHeight(16);
        pane.setPrefWidth(46);
        

        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger Bold", 12.0));
        label.setTextAlignment(TextAlignment.CENTER);
        label.setText(text);
        label.setTranslateX(3);
        label.setTranslateY(1);


        pane.getChildren().add(label);


        return pane;
    }

    public Route getRoute(){
        return route;
    }

}
