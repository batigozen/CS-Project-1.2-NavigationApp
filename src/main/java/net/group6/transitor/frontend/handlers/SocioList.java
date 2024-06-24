package net.group6.transitor.frontend.handlers;

import java.util.LinkedList;

import javafx.scene.Group;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.socioeconomic.SocioEconomicArea;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.SocioArea.DetailPane;
import net.group6.transitor.frontend.uielements.SocioArea.SocioAreaDot;

public class SocioList {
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
        PostCode postCode = socio.getPostCode();
        Coordinate coord = postCode.getCoordinate();
        DetailPane pane = new DetailPane(socio.getPostCode().getPostalCode(), Double.toString(Math.round(socio.getScore() * 1000.0)/1000.0));
        SocioAreaDot dot = new SocioAreaDot(translator.getXPosition(coord), translator.getYPosition(coord), pane, socio.getScore());
        map.getChildren().addAll(dot);
    }

    public void addShow(SocioEconomicArea socio) {
        socioList.add(socio);
        PostCode postCode = socio.getPostCode();
        Coordinate coord = postCode.getCoordinate();
        DetailPane pane = new DetailPane(socio.getPostCode().getPostalCode(), Double.toString(Math.round(socio.getScore() * 1000.0)/1000.0));
        SocioAreaDot dot = new SocioAreaDot(translator.getXPosition(coord), translator.getYPosition(coord), pane, socio.getScore());
        map.getChildren().addAll(dot);
        pane.setVisible(true);
        map.zoomInToCoordinate(coord, 2);
    }

    public void clear() {
        socioList.clear();
        map.getChildren().clear();
    }

    public void delete(SocioEconomicArea socio) {
        socioList.remove(socio);
        PostCode postCode = socio.getPostCode();
        Coordinate coord = postCode.getCoordinate();
        for (int i = 0; i < map.getChildren().size(); i++) {
            Group dot = (Group) map.getChildren().get(i);
            if (dot.getLayoutX() == translator.getXPosition(coord) && dot.getLayoutY() == translator.getYPosition(coord)) {
                map.getChildren().remove(i);
                break;
            }
        }
    }

    public LinkedList<SocioEconomicArea> getSocioList() {
        return socioList;
    }

    
}
