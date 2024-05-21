package net.group6.transitor.frontend.handlers;

import java.util.LinkedList;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import net.group6.transitor.backend.models.bus.BusRoute;
import net.group6.transitor.backend.models.routing.BusPath;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.routing.Path;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteCard.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine.RouteLine;

/**
 * RouteList
 * 
 * RouteList is a list of routes that are displayed on the map
 * 
 * @attribute routeList The list of routes
 * @attribute routeCards The list of route cards
 * @attribute routeLines The list of route lines
 * @attribute routePane The pane to display the route cards
 * @attribute map The map to display the route lines
 */
public class RouteList {
    private LinkedList<Route> routeList = new LinkedList<>();
    private LinkedList<RouteCard> routeCards = new LinkedList<>();
    private LinkedList<RouteLine> routeLines = new LinkedList<>();
    private Pane routePane;
    private MapView map;
    private double listLength = 0;
    
    /**
     * Create a new RouteList instance
     * 
     * @param map       The map to display the route lines
     * @param routePane The pane to display the route cards
     */
    public RouteList(MapView map, Pane routePane) {
        this.routePane = routePane;
        this.map = map;
    }

    /**
     * Add a route to the list (only if it is not already in the list)
     * 
     * @param route The route to add
     */
    public void add(Route route) {
        if (routeList.contains(route))
            return;

        routeList.add(route);
        addCard(route);
        addLine(route);
    }

    /**
     * Clear the route list and remove all route cards and lines
     */
    public void clear() {
        for (Node node : routeCards) {
            routePane.getChildren().remove(node);
        }

        for (Node node : routeLines) {
            map.getChildren().remove(node);
        }

        routeList.clear();
        routeCards.clear();
        routeLines.clear();

        listLength = 0;
    }

    /**
     * Add a route card to the list and pane
     * 
     * @param route The route to add
     */
    private void addCard(Route route) {
        // FOR TEST PURPOSES ONLY - TODO REMOVE
        LinkedList<Coordinate> list = new LinkedList<>();
        Coordinate fakecoord = new Coordinate(50.85105369536339, 5.695968756893518);
        Coordinate fakecoord2 = new Coordinate(50.85326973847749, 5.696636333606062);
        list.add(fakecoord);
        list.add(fakecoord2);
        BusRoute busRoute= new BusRoute(90796, "ARR", "12", "Maastricht Boschpoort - Villapark", "",3, "007446", "ffffff", "");
        BusPath fakepath = new BusPath(list, 100.0, 200.0, TransportType.BUS, "Maastricht Station", "Maastricht Station", busRoute);
        route.add(fakepath);
        // FOR TEST PURPOSES ONLY - TODO REMOVE

        RouteCard card = new RouteCard(route);
        double yCoord = listLength + 240;
        card.setLayoutY(yCoord);
        card.setLayoutX(10);
        routePane.getChildren().add(card);
        routeCards.add(card);
        EventHandler.initRouteCardEvent(card, this);

        listLength += card.getPrefHeight() + 10;
    }

    /**
     * Add a route line to the map
     * 
     * @param route The route to add
     */
    private void addLine(Route route) {
        RouteLine routeLine = new RouteLine(route, new CoordinateTranslator(map));
        map.getChildren().add(routeLine);
        routeLines.add(routeLine);
        EventHandler.initRouteLineEvent(routeLine, this);
    }

    /**
     * Get the list of routes
     * 
     * @return The list of routes
     */
    public LinkedList<Route> getRouteList() {
        return routeList;
    }

    public LinkedList<RouteLine> getLineList() {
        return routeLines;
    }

    public LinkedList<RouteCard> getCardList() {
        return routeCards;
    }

    public void openCloseCard(RouteCard card) {
        double newHeight = 0;
        if (card.showInfo()) {
            int size = card.getRoute().size();
            newHeight = 35 + (size * 45);
        } else {
            int size = card.getRoute().size();
            newHeight = -(35 + (size * 45));
        }

        boolean found = false;
        for (RouteCard c : routeCards) {
            if (found) {
                c.setTranslateY(c.getTranslateY() + newHeight);
            }
            if (card.equals(c)) {
                found = true;
            }
        }
        listLength += newHeight;
    }

    public void setOpacity(RouteCard card, double opacity, boolean showLabel) {
        Route cardRoute = card.getRoute();
        for (RouteCard c : routeCards) {
            Route lineRoute = c.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                c.setOpacity(opacity);
            }
        }

        for (RouteLine l : routeLines) {
            Route lineRoute = l.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                l.setOpacity(opacity);
            } else {
                l.showLabel(showLabel);
            }
        }
    }

    public void setOpacity(RouteLine line, double opacity, boolean showLabel) {
        Route cardRoute = line.getRoute();
        for (RouteCard c : routeCards) {
            Route lineRoute = c.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                c.setOpacity(opacity);
            }
        }

        for (RouteLine l : routeLines) {
            Route lineRoute = l.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                l.setOpacity(opacity);
            } else {
                l.showLabel(showLabel);
            }
        }
    }

    public void deleteRoute(Route route) {
        boolean found = false;
        double height = 0;
        RouteCard cardToRemove = null;

        for (RouteCard c : routeCards) {
            if (found) {
                c.setTranslateY(c.getTranslateY() - height);
            }

            if (route.equals(c.getRoute())) {
                height = c.getPrefHeight() + 10;
                listLength -= height;
                routePane.getChildren().remove(c);
                cardToRemove = c;
                found = true;
            }
        }

        if (cardToRemove != null) {
            routeCards.remove(cardToRemove);
        }

        RouteLine lineToRemove = null;
        for (RouteLine l : routeLines) {
            if (route.equals(l.getRoute())) {
                map.getChildren().remove(l);
                lineToRemove = l;
            }
        }

        if (lineToRemove != null) {
            routeLines.remove(lineToRemove);
        }

        routeList.remove(route);
    }
}
