package net.group6.transitor.frontend.uielements;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.handlers.CoordinateTranslator;
import net.group6.transitor.frontend.handlers.RouteColor;
import net.group6.transitor.backend.models.RouteConfig.TransportationType;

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
    private static final double LINE_WIDTH = 6;
    private static final double DOT_RADIUS = 7;
    private static final double DOT_STROKE_WIDTH = 3;
    private static final double LABEL_OFFSET_X = -57;
    private static final double LABEL_OFFSET_Y = -9;

    private Route route;
    private CoordinateTranslator trans;
    private boolean dashed;

    private RouteLineLabel startLabel;
    private RouteLineLabel endLabel;        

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

        startLabel = new RouteLineLabel(from.getPostalCode());
        endLabel = new RouteLineLabel(to.getPostalCode());

        Group startDot = createDot(trans.getXPosition(start), trans.getYPosition(start), startLabel);

        for (Coordinate coordinate : route) {
            Line line = createLine(trans.getXPosition(start), trans.getYPosition(start), trans.getXPosition(coordinate),
                    trans.getYPosition(coordinate));
            this.getChildren().add(line);
            start = coordinate;
        }

        Coordinate end = route.getLast();
        Group endDot = createDot(trans.getXPosition(end), trans.getYPosition(end), endLabel);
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
        line.setStrokeWidth(LINE_WIDTH);
        line.setStroke(javafx.scene.paint.Color.web(RouteColor.getColorByID(route.getId())));
        line.setStrokeType(StrokeType.CENTERED);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        // if (dashed)
        //     line.getStrokeDashArray().addAll(7d);

        return line;
    }

    /**
     * Create a dot at a given position
     * 
     * @param posX The x position of the dot
     * @param posY The y position of the dot
     * @return The dot
     */
    private Group createDot(double posX, double posY, RouteLineLabel label) {
        Group group = new Group();

        Circle circle = new Circle(DOT_RADIUS);
        circle.setFill(javafx.scene.paint.Color.WHITE);
        circle.setStroke(javafx.scene.paint.Color.BLACK);
        circle.setStrokeWidth(DOT_STROKE_WIDTH);

        label.setLayoutX(LABEL_OFFSET_X);
        label.setLayoutY(LABEL_OFFSET_Y);
        label.setVisible(false);

        group.setLayoutX(posX);
        group.setLayoutY(posY);
        group.getChildren().addAll(circle, label);
        return group;
    }

    public Route getRoute() {
        return route;
    }

    public void showLabel(boolean enabled){
        startLabel.setVisible(enabled);
        endLabel.setVisible(enabled);
    }

    public void setLineScale(double scaleFactor){
        System.out.println(scaleFactor);
        for (Node node : this.getChildren()) {
            if (node instanceof Line){
                ((Line)node).setStrokeWidth(LINE_WIDTH*scaleFactor);
            }
        }
    }

    public void setDotScale(double scaleFactor){
        if (scaleFactor<0.4) scaleFactor = 0.4;
        System.out.println(scaleFactor);
        for (Node node : this.getChildren()) {
            if (node instanceof Group){
                for (Node groupNode : ((Group)node).getChildren()) {
                    if (groupNode instanceof Circle){
                        ((Circle)groupNode).setRadius(scaleFactor*DOT_RADIUS);
                        ((Circle)groupNode).setStrokeWidth(scaleFactor*DOT_STROKE_WIDTH);
                    }

                    if (groupNode instanceof RouteLineLabel){
                        ((RouteLineLabel)groupNode).setScaleX(scaleFactor);
                        ((RouteLineLabel)groupNode).setScaleY(scaleFactor);
                        ((RouteLineLabel)groupNode).setLayoutX((LABEL_OFFSET_X*(scaleFactor/2)+(LABEL_OFFSET_X/2)));
                    }
                }
            }
        }
    }

}
