package net.group6.transitor.frontend.uielements.RouteLine;

import java.util.*;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeType;
import net.group6.transitor.frontend.handlers.CoordinateTranslator;
import net.group6.transitor.frontend.handlers.RouteColor;
import net.group6.transitor.utils.Logger;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.models.bus.BusRoute;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.BusPath;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.Path;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.routing.ActualCalculator;

/**
 * Display a route line on the map
 * 
 * @attribute route The route to display
 * @attribute trans The coordinate translator
 * 
 * @see Path
 * @see CoordinateTranslator
 * @see Group
 */
public class RouteLine extends Group {
    private static final double LINE_WIDTH = 4;
    private static final double DOT_RADIUS = 6;
    private static final double DOT_RADIUS_SMALL = 3;

    private static final double DOT_STROKE_WIDTH = 2.5;
    private static final double LABEL_OFFSET_X = -57;
    private static final double LABEL_OFFSET_Y = -9;

    private Route route;
    private CoordinateTranslator trans;
    private boolean dashed;

    private RouteLineLabel startLabel;
    private RouteLineLabel endLabel;

    /**
     * Create a new RouteLine instance and draws it on the map
     * 
     * @param route The route to display
     * @param trans The coordinate translator
     */
    public RouteLine(Route route, CoordinateTranslator trans) {
        super();
        this.route = route;
        this.trans = trans;
        this.dashed = (route.getTransportType() == TransportType.WALK);

        // Call initialization method
        createRoute();
    }

    /**
     * Draw out the full route on the map
     */
    private void createRoute() {

        // Define start and end points
        Coordinate start = route.getFirst().getFirst();
        Coordinate end = route.getLast().getLast();

        // Define starting and ending postcodes
        PostCode from = route.getFromCode();
        PostCode to = route.getToCode();

        // Define route line labels
        startLabel = new RouteLineLabel(from.getPostalCode());
        endLabel = new RouteLineLabel(to.getPostalCode());
        ArrayList<Group> intermediateDots = new ArrayList<>();

        // run aerial calculation for missing bus routes shapes
        
        // Draw out each path in the route
        for (Path path : route) {
            // Draw line between the starting and ending coordinates

            if(path.isEmpty()) {
                ActualCalculator calculator = new ActualCalculator();
                LinkedList<Coordinate> list;
                try {
                    list = calculator.getRoute(start, end);
                    path.addAll(list.stream().toList());
                } catch (NoRouteFoundException e) {
                    e.printStackTrace();
                }
                
            }

            Coordinate pathStart = path.getFirst();
            for (Coordinate coordinate : path) {
                Line line = createLine(trans.getXPosition(
                        pathStart),
                        trans.getYPosition(
                                pathStart),
                        trans.getXPosition(coordinate),
                        trans.getYPosition(coordinate), path);
                this.getChildren().add(line);
                pathStart = coordinate;
            }

            // Find starting and ending coordinates of the path
            Coordinate endPath = path.getLast();

            if (!endPath.equals(end)) {
                // TODO Step label? Maybe indicating bus stop name?
                // RouteLineLabel stepLabel = new RouteLineLabel(path.getTo().getPostalCode());
                Group stepDot = createIntermediateDot(trans.getXPosition(endPath), trans.getYPosition(endPath));
                intermediateDots.add(stepDot);
                this.getChildren().add(stepDot);

            }
        }

        // Define and draw starting and ending dots
        Group startDot = createDot(trans.getXPosition(start), trans.getYPosition(start), startLabel);
        Group endDot = createDot(trans.getXPosition(end), trans.getYPosition(end), endLabel);

        for (Group dot : intermediateDots) {
           dot.toFront();
        }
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
    private Line createLine(double startX, double startY, double endX, double endY, Path path) {
        // Define line
        Line line = new Line(startX, startY, endX, endY);

        // Set line stroke
        line.setStrokeWidth(LINE_WIDTH);

        // Set line color
        if (path instanceof BusPath) {
            BusRoute bRoute = ((BusPath) path).getBusRoute();
            line.setStroke(javafx.scene.paint.Color.web(bRoute.getRouteColor()));
        } else {
            line.setStroke(javafx.scene.paint.Color.web(RouteColor.getColorByID(route.getRouteId())));
        }
        line.setStrokeType(StrokeType.CENTERED);
        line.setStrokeLineCap(StrokeLineCap.ROUND);

        // Set line style (dashed / solid)
        // TODO Fix this to have it work with the new route type
        // if (dashed)
        // line.getStrokeDashArray().addAll(7d);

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

    /**
     * Create a dot at a given position
     * 
     * @param posX The x position of the dot
     * @param posY The y position of the dot
     * @return The dot
     */
    private Group createIntermediateDot(double posX, double posY) { // TODO RouteLineLabel label
        Group group = new Group();

        Circle circle = new Circle(DOT_RADIUS_SMALL);
        circle.setFill(javafx.scene.paint.Color.BLACK);

        // TODO Stop Label
        // label.setLayoutX(LABEL_OFFSET_X);
        // label.setLayoutY(LABEL_OFFSET_Y);
        // label.setVisible(false);

        group.setLayoutX(posX);
        group.setLayoutY(posY);
        group.getChildren().addAll(circle); // TODO add "label"
        return group;
    }

    public Route getRoute() {
        return route;
    }

    public void showLabel(boolean enabled) {
        startLabel.setVisible(enabled);
        endLabel.setVisible(enabled);
    }

    public void setLineScale(double scaleFactor) {
        for (Node node : this.getChildren()) {
            if (node instanceof Line) {
                ((Line) node).setStrokeWidth(LINE_WIDTH * scaleFactor);
            }
        }
    }

    public void setDotScale(double scaleFactor) {
        if (scaleFactor < 0.4)
            scaleFactor = 0.4;
        for (Node node : this.getChildren()) {
            if (node instanceof Group) {
                for (Node groupNode : ((Group) node).getChildren()) {
                    if (groupNode instanceof Circle) {
                        ((Circle) groupNode).setRadius(scaleFactor * DOT_RADIUS);
                        ((Circle) groupNode).setStrokeWidth(scaleFactor * DOT_STROKE_WIDTH);
                    }

                    if (groupNode instanceof RouteLineLabel) {
                        ((RouteLineLabel) groupNode).setScaleX(scaleFactor);
                        ((RouteLineLabel) groupNode).setScaleY(scaleFactor);
                        ((RouteLineLabel) groupNode)
                                .setLayoutX((LABEL_OFFSET_X * (scaleFactor / 2) + (LABEL_OFFSET_X / 2)));
                    }
                }
            }
        }
    }

}
