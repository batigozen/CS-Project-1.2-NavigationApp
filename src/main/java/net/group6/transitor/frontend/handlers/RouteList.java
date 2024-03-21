package net.group6.transitor.frontend.handlers;

import java.util.ArrayList;

import javafx.scene.layout.Pane;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine;

public class RouteList {
    private ArrayList<Route> routeList = new ArrayList<>();
    private Pane routePane;
    private MapView map;

    public RouteList(MapView map, Pane routePane){
        this.routePane = routePane;
        this.map = map;
    }

    public void add(Route route){
        routeList.add(route);
        addCard(route);
        addLine(route);
    }

    private void addCard(Route route){
        RouteCard card = new RouteCard(route);
        routeList.size();
        double yCoord = ((routeList.size() - 1)*60) + 200;
        card.setLayoutY(yCoord);
        card.setLayoutX(10);
        routePane.getChildren().add(card);
    }

    private void addLine(Route route){
        RouteLine routeLine = new RouteLine(route, new CoordinateTranslator(map));
        map.getChildren().add(routeLine);
    }

    public ArrayList<Route> getList(){
        return routeList;
    }
}
