package net.group6.transitor.frontend.handlers;

import java.util.ArrayList;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import net.group6.transitor.backend.models.routing.Path;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine;
import net.group6.transitor.utils.Config;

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
    private ArrayList<Path> routeList = new ArrayList<>();
    private ArrayList<RouteCard> routeCards = new ArrayList<>();
    private ArrayList<RouteLine> routeLines = new ArrayList<>();
    private Pane routePane;
    private MapView map;
    private Config config;

    /**
     * Create a new RouteList instance
     * 
     * @param map       The map to display the route lines
     * @param routePane The pane to display the route cards
     */
    public RouteList(MapView map, Pane routePane, Config config) {
        this.routePane = routePane;
        this.map = map;
        this.config = config;
    }

    /**
     * Add a route to the list (only if it is not already in the list)
     * 
     * @param route The route to add
     */
    public void add(Path route) {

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

    }

    /**
     * Add a route card to the list and pane
     * 
     * @param route The route to add
     */
    private void addCard(Path route) {
        RouteCard card = new RouteCard(route);
        routeList.size();
        double yCoord = ((routeList.size() - 1) * 80) + 240;
        card.setLayoutY(yCoord);
        card.setLayoutX(10);
        routePane.getChildren().add(card);
        routeCards.add(card);
        EventHandler.initRouteCardEvent(card, this);
    }

    /**
     * Add a route line to the map
     * 
     * @param route The route to add
     */
    private void addLine(Path route) {
        RouteLine routeLine = new RouteLine(route, new CoordinateTranslator(map, config));
        map.getChildren().add(routeLine);
        routeLines.add(routeLine);
        EventHandler.initRouteLineEvent(routeLine, this);
    }

    /**
     * Get the list of routes
     * 
     * @return The list of routes
     */
    public ArrayList<Path> getRouteList() {
        return routeList;
    }

    public ArrayList<RouteLine> getLineList() {
        return routeLines;
    }

    public ArrayList<RouteCard> getCardList() {
        return routeCards;
    }
}
