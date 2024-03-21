package net.group6.transitor.frontend;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import net.group6.transitor.backend.database.Database;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.DistType;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.handlers.CoordinateTranslator;
import net.group6.transitor.frontend.handlers.RouteColor;
import net.group6.transitor.frontend.handlers.RouteList;
import net.group6.transitor.frontend.handlers.StyleHandler;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteCard;
import net.group6.transitor.frontend.uielements.RouteLine;

public class Controller implements Initializable {
    // Global Variables
    // ========================================================================================================================
    private boolean bikeSelected = true;
    private boolean walkSelected = false;
    private Database database;
    MapView map;
    RouteList routeList;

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
        // Initialize Map
        map = new MapView("map.jpg");
        routeList = new RouteList(map, RoutesPane);
        UIPane.getChildren().add(map);

        // Initialize Database
        database = new Database();

        // // TODO Remove this test:
        // Coordinate coord1 = new Coordinate(5.6984060398564, 50.8489078372576);
        // Coordinate coord3 = new Coordinate(5.7342847853829, 50.8391149701999);
        // Coordinate coord2 = new Coordinate(5.712782122112466, 50.85117161280495);

        // Coordinate coord4 = new Coordinate(5.6886702460439, 50.8639579030092);
        // Coordinate coord6 = new Coordinate(5.6497485021983, 50.8378171995227);

        // Route route = new Route(10.2, 10, "bike", "routed");
        // route.setId(2);
        // route.add(coord1);
        // route.add(coord2);
        // route.add(coord3);

        // Route route2 = new Route(7.2, 12, "walk", "aerial");

        // route2.setId(1);
        // route2.add(coord4);
        // route2.add(coord6);

        // routeList.add(route);
        // routeList.add(route2);
    }

    // UI Handlers
    // ============================================================================================================================
    // Buttons
    @FXML
    private void BikeButtonClick(ActionEvent event) {
        //bikeSelected = !bikeSelected;
        bikeSelected = true;
        //StyleHandler.ChangeButtonSelection(BikeButton, bikeSelected);
        updateButtondStyle();
    }

    @FXML
    private void WalkButtonClick(ActionEvent event) {
        //walkSelected = !walkSelected;
        bikeSelected = false;
        //StyleHandler.ChangeButtonSelection(WalkButton, walkSelected);
        updateButtondStyle();
    }

    private void updateButtondStyle(){
        StyleHandler.ChangeButtonSelection(BikeButton, bikeSelected);
        StyleHandler.ChangeButtonSelection(WalkButton, !bikeSelected);
    }

    @FXML
    private void GoButtonClick(ActionEvent event) {
        RoutesPane.setVisible(true);
<<<<<<< HEAD
        
        String from = FromTextField.getText();
        String to = ToTextField.getText();

        StyleHandler.DiplayTextFiledError(FromTextField, true);

        
=======
        boolean error = false;

        // Retrieve postalcode information
        String fromString = FromTextField.getText();
        PostCode from = null;
        try {
            from = database.retrievePostalCode(fromString);
        } catch (Exception e) {
            // Show error if postalcodes are not found
            StyleHandler.DiplayTextFiledError(FromTextField, true);
            error = true;
            System.out.println(e.getMessage());
        }

        String toString = ToTextField.getText();
        PostCode to = null;
        try {
            to = database.retrievePostalCode(toString);
        } catch (Exception e) {
            // Show error if postalcodes are not found
            StyleHandler.DiplayTextFiledError(ToTextField, true);
            error = true;
            System.out.println(e.getMessage());
        }

        if (error || from == null || to == null) {
            return;
        }

        // Draw routes
        Route route = new Route(from, to, bikeSelected ? "bike" : "walk", DistType.AERIAL);
        routeList.add(route);

>>>>>>> 8bb1a35b5737a5851dfbe794fb7ed20c89ddbdd1
    }

    // TextFields
    @FXML
    private void TextFieldChanged(ActionEvent event) {
<<<<<<< HEAD
        
=======
        StyleHandler.DiplayTextFiledError(FromTextField, false);
        StyleHandler.DiplayTextFiledError(ToTextField, false);
>>>>>>> 8bb1a35b5737a5851dfbe794fb7ed20c89ddbdd1
    }

}
