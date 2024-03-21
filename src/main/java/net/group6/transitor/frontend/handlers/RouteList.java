package net.group6.transitor.frontend.handlers;

import java.util.ArrayList;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine;

public class RouteList {
    private ArrayList<Route> routeList = new ArrayList<>();
    private ArrayList<RouteCard> routeCards = new ArrayList<>();
    private ArrayList<RouteLine> routeLines = new ArrayList<>();
    private Pane routePane;
    private MapView map;

    public RouteList(MapView map, Pane routePane){
        this.routePane = routePane;
        this.map = map;
    }

    public void add(Route route){

        if(routeList.contains(route))
            return;

        routeList.add(route);
        addCard(route);
        addLine(route);
    }

    public void clear(){
        for (Node node : routeCards) {
                routePane.getChildren().remove(node);
        }

        for (Node node : routeLines) {
                map.getChildren().remove(node);
        }

        routeList.clear();

    }

    private void addCard(Route route){
        RouteCard card = new RouteCard(route);
        routeList.size();
        double yCoord = ((routeList.size() - 1)*70) + 210;
        card.setLayoutY(yCoord);
        card.setLayoutX(10);
        routePane.getChildren().add(card);
        routeCards.add(card);
    }

    private void addLine(Route route){
        RouteLine routeLine = new RouteLine(route, new CoordinateTranslator(map));
        map.getChildren().add(routeLine);
        routeLines.add(routeLine);
    }

    public ArrayList<Route> getList(){
        return routeList;
    }
}
