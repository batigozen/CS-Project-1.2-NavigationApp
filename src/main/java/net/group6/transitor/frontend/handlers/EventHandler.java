package net.group6.transitor.frontend.handlers;

import javafx.scene.Node;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.frontend.uielements.RouteCard.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine.RouteLine;

public class EventHandler {

    public static void initRouteCardEvent(RouteCard card, RouteList list) {

        card.setOnMouseEntered(event -> {
            setOpacityCard(card, list, 0.5, true);
        });

        card.setOnMouseExited(event -> {
            setOpacityCard(card, list, 1, false);
        });

        card.setOnMousePressed(event -> {

            if (card.showInfo()){
                Route cardRoute = card.getRoute();
                boolean found = false;
                for (RouteCard c : list.getCardList()) {
                    Route lineRoute = c.getRoute();
                    if (found){
                        int size = c.getRoute().size();
                        double newHeight =  35 + (size*45);

                        c.setTranslateY(c.getTranslateY() + newHeight);
                    }
                    if (cardRoute.equals(lineRoute)) {
                        found = true;
                    }
                }
            } else {
                Route cardRoute = card.getRoute();
                boolean found = false;
                for (RouteCard c : list.getCardList()) {
                    Route lineRoute = c.getRoute();
                    if (found){
                        int size = c.getRoute().size();
                        double newHeight =  35 + (size*45);

                        c.setTranslateY(c.getTranslateY() - newHeight);
                    }
                    if (cardRoute.equals(lineRoute)) {
                        found = true;
                    }
                }

            }
        });
    }

    private static void setOpacityCard(RouteCard card, RouteList list, double opacity, boolean showLabel) {

        Route cardRoute = card.getRoute();
        for (RouteCard c : list.getCardList()) {
            Route lineRoute = c.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                c.setOpacity(opacity);
            }
        }

        for (RouteLine l : list.getLineList()) {
            Route lineRoute = l.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                l.setOpacity(opacity);
            } else {
                l.showLabel(showLabel);
            }
        }
    }

    public static void initRouteLineEvent(RouteLine card, RouteList list) {

        card.setOnMouseEntered(event -> {
            setOpacityLine(card, list, 0.5, true);
        });

        card.setOnMouseExited(event -> {
            setOpacityLine(card, list, 1, false);
        });

        card.setOnMousePressed(event -> {
            setOpacityLine(card, list, 0, true);
        });
    }

    private static void setOpacityLine(RouteLine line, RouteList list, double opacity, boolean showLabel) {

        Route cardRoute = line.getRoute();
        for (RouteCard c : list.getCardList()) {
            Route lineRoute = c.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                c.setOpacity(opacity);
            }
        }

        for (RouteLine l : list.getLineList()) {
            Route lineRoute = l.getRoute();

            if (!cardRoute.equals(lineRoute)) {
                l.setOpacity(opacity);
            } else {
                l.showLabel(showLabel);
            }
        }
    }

}
