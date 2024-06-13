package net.group6.transitor.frontend.handlers;
import net.group6.transitor.frontend.uielements.RouteCard.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine.RouteLine;
import net.group6.transitor.frontend.uielements.SocioArea.SocioAreaDot;

public class EventHandler {
    private static double dragDeltaX;

    public static void initRouteCardEvent(RouteCard card, RouteList list) {

        card.setOnMouseEntered(event -> {
            list.setOpacity(card,0.5,true);
        });

        card.setOnMouseExited(event -> {
            list.setOpacity(card, 1, false);
        });

        card.setOnMouseClicked(event -> {
            list.openCloseCard(card);
        });

        card.setOnMousePressed(event -> {
            dragDeltaX = event.getScreenX();
        });

        card.setOnMouseDragged(event -> {
            if(Math.abs(event.getScreenX() - dragDeltaX) > 100){
                list.deleteRoute(card.getRoute());
            }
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

    public static void initAreaDotEvent(SocioAreaDot dot) {
        dot.setOnMouseEntered(event -> {
            dot.showDetailPane();
        });

        dot.setOnMouseExited(event -> {
            //dot.hideDetailPane();
        });

        dot.setOnMouseClicked(event -> {
            dot.showDetailPane();
        });
    }

}
