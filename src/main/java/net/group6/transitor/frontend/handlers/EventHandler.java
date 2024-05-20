package net.group6.transitor.frontend.handlers;

import net.group6.transitor.frontend.uielements.RouteCard.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine.RouteLine;

public class EventHandler {

    public static void initRouteCardEvent(RouteCard card, RouteList list) {

        card.setOnMouseEntered(event -> {
            list.setOpacity(card,0.5,true);
        });

        card.setOnMouseExited(event -> {
            list.setOpacity(card, 1, false);
        });

        card.setOnMousePressed(event -> {
            list.openCloseCard(card);
        });
            
    }

    public static void initRouteLineEvent(RouteLine line, RouteList list) {

        line.setOnMouseEntered(event -> {
            list.setOpacity(line, 0.5, true);
        });

        line.setOnMouseExited(event -> {
            list.setOpacity(line, 1, false);
        });

        line.setOnMousePressed(event -> {
            list.setOpacity(line, 0, true);
        });
    }

}
