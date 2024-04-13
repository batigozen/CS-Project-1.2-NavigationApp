package net.group6.transitor.frontend.handlers;

import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.uielements.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine;

public class EventHandler {
    
    public static void initRouteCardEvent(RouteCard card, RouteList list){
        
        card.setOnMouseEntered(event -> { 
            setOpacityCard(card, list, 0.5);
        });

        card.setOnMouseExited(event -> { 
            setOpacityCard(card, list, 1);
        });

        card.setOnMousePressed(event -> { 
            setOpacityCard(card, list, 0);
        });
    }

    private static void setOpacityCard(RouteCard card, RouteList list, double opacity){

        Route cardRoute = card.getRoute();
        for (RouteCard c : list.getCardList()) {
            Route lineRoute = c.getRoute();
            
            if(!cardRoute.equals(lineRoute)){
                c.setOpacity(opacity);
            }
        }

        for (RouteLine l : list.getLineList()) {
            Route lineRoute = l.getRoute();
            
            if(!cardRoute.equals(lineRoute)){
                l.setOpacity(opacity);
            }
        }
    }

    public static void initRouteLineEvent(RouteLine card, RouteList list){
        
        card.setOnMouseEntered(event -> { 
            setOpacityLine(card, list, 0.5);
        });

        card.setOnMouseExited(event -> { 
            setOpacityLine(card, list, 1);
        });

        card.setOnMousePressed(event -> { 
            setOpacityLine(card, list, 0);
        });
    }

    private static void setOpacityLine(RouteLine card, RouteList list, double opacity){

        Route cardRoute = card.getRoute();
        for (RouteCard c : list.getCardList()) {
            Route lineRoute = c.getRoute();
            
            if(!cardRoute.equals(lineRoute)){
                c.setOpacity(opacity);
            }
        }

        for (RouteLine l : list.getLineList()) {
            Route lineRoute = l.getRoute();
            
            if(!cardRoute.equals(lineRoute)){
                l.setOpacity(opacity);
            }
        }
    }


}
