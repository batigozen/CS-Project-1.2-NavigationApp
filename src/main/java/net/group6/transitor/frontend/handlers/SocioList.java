package net.group6.transitor.frontend.handlers;

import java.util.LinkedList;

import javafx.scene.Group;
import javafx.scene.shape.Circle;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.socioeconomic.SocioEconomicArea;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteLine.RouteLineLabel;

public class SocioList {
    private static final double DOT_RADIUS = 6;
    private static final double DOT_STROKE_WIDTH = 2.5;
    private static final double LABEL_OFFSET_X = -57;
    private static final double LABEL_OFFSET_Y = -9;
    private MapView map;
    private CoordinateTranslator translator;
    private LinkedList<SocioEconomicArea> socioList = new LinkedList<SocioEconomicArea>();
    
    /**
     * Create a new SocioList instance
     * 
     * @param map The map view to display the map
     */
    public SocioList(MapView map) {
        this.map = map;
        this.translator = new CoordinateTranslator(map);
    }

    public void add(SocioEconomicArea socio) {
        socioList.add(socio);
        Coordinate coord = socio.getCoordinate();
        Group dot = createDot(translator.getXPosition(coord), translator.getYPosition(coord), null);
        map.getChildren().addAll(dot);
    }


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
}
