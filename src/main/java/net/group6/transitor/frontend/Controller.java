package net.group6.transitor.frontend;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.handlers.CoordinateTranslator;
import net.group6.transitor.frontend.handlers.RouteColor;
import net.group6.transitor.frontend.handlers.StyleHandler;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine;

public class Controller implements Initializable {
    // Global Variables
    // ========================================================================================================================
    boolean bikeSelected = true;
    boolean walkSelected = false;

    // UI Elements
    // ===========================================================================================================================
    @FXML
    private Button BikeButton;

    @FXML
    private Button WalkButton;

    @FXML
    private Button GoButton;

    @FXML
    private TextField FromTextField;

    @FXML
    private TextField ToTextField;

    @FXML
    private Pane UIPane;

    @FXML
    private Pane RoutesPane;

    // Initialisation
    // ========================================================================================================================
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        MapView map = new MapView("map3.jpg");
        // map.toBack();
        UIPane.getChildren().add(map);

        // TODO Remove this test:
        Coordinate coord1 = new Coordinate(5.68984481307892, 50.84329622913405);
        Coordinate coord2 = new Coordinate(5.696351733656708, 50.85665114460541);
        Coordinate coord3 = new Coordinate(5.712782122112466, 50.85117161280495);
        Route route = new Route(10.2, 10, "bike");
        route.add(coord1);
        route.add(coord2);
        route.add(coord3);

        RouteLine routeLine = new RouteLine(route, new CoordinateTranslator(map));
        map.getChildren().add(routeLine);

    }

    // UI Handlers
    // ============================================================================================================================
    // Buttons
    @FXML
    private void BikeButtonClick(ActionEvent event) {
        bikeSelected = !bikeSelected;
        StyleHandler.ChangeButtonSelection(BikeButton, bikeSelected);
    }

    @FXML
    private void WalkButtonClick(ActionEvent event) {
        walkSelected = !walkSelected;
        StyleHandler.ChangeButtonSelection(WalkButton, walkSelected);
    }

    @FXML
    private void GoButtonClick(ActionEvent event) {
        RoutesPane.setVisible(true);

        RouteCard card = new RouteCard("bike", RouteColor.RED, "aerial", 30, 12.5);
        card.setLayoutY(200);
        card.setLayoutX(10);
        RoutesPane.getChildren().add(card);
    }

    // TextFields
    @FXML
    private void TextFieldChanged(ActionEvent event) {

    }

}
