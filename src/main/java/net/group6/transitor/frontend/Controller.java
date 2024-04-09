package net.group6.transitor.frontend;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.shape.SVGPath;
import net.group6.transitor.backend.database.Database;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.models.DistType;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.backend.models.RouteType;
import net.group6.transitor.backend.models.TransportationType;
import net.group6.transitor.frontend.handlers.RouteList;
import net.group6.transitor.frontend.handlers.StyleHandler;
import net.group6.transitor.frontend.uielements.MapView;

/**
 * Controller
 * 
 * Controller is the main controller for the frontend of the application
 * 
 * @attribute bikeSelected Boolean to check if the bike button is selected
 * @attribute walkSelected Boolean to check if the walk button is selected
 * @attribute database The database object
 * @attribute map The map object
 * @attribute routeList The route list object
 */
public class Controller implements Initializable {
    // Global Variables
    // ========================================================================================================================
    private TransportationType selectedTransportationType = TransportationType.BIKE;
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
    private Button BusButton;

    @FXML
    private Button GoButton;

    @FXML
    private Button ClearButton;

    @FXML
    private TextField FromTextField;

    @FXML
    private TextField ToTextField;

    @FXML
    private Pane UIPane;

    @FXML
    private Pane RoutesPane;

    @FXML
    private SVGPath WarningSymbol;

    // Initialisation
    // ========================================================================================================================

    /**
     * Initialize the controller
     * 
     * @param location  The location of the controller
     * @param resources The resources of the controller
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize Map
        map = new MapView("map.jpg");
        routeList = new RouteList(map, RoutesPane);
        UIPane.getChildren().add(map);

        // Initialize Database
        try {
            database = new Database();
        } catch (Exception e) {
            // TODO Show error message on GUI
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
    }

    // UI Handlers
    // ============================================================================================================================
    // Buttons

    /**
     * Handle the bike button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void BikeButtonClick(ActionEvent event) {
        selectedTransportationType = TransportationType.BIKE;
        updateButtondStyle();
    }

    /**
     * Handle the walk button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void WalkButtonClick(ActionEvent event) {
        selectedTransportationType = TransportationType.WALK;
        updateButtondStyle();
    }

    /**
     * Handle the bus button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void BusButtonClick(ActionEvent event) {
        selectedTransportationType = TransportationType.BUS;
        updateButtondStyle();
    }

    /**
     * Handle the clear button click
     */
    @FXML
    private void ClearButtonClick() {
        RoutesPane.setVisible(false);
        FromTextField.setText("");
        ToTextField.setText("");

        StyleHandler.DiplayTextFieldError(FromTextField, false);
        StyleHandler.DiplayTextFieldError(ToTextField, false);
        WarningSymbol.setVisible(false);

        routeList.clear();
    }

    /**
     * Update the button style
     */
    private void updateButtondStyle() {
        StyleHandler.ChangeButtonSelection(BikeButton, selectedTransportationType == TransportationType.BIKE);
        StyleHandler.ChangeButtonSelection(WalkButton, selectedTransportationType == TransportationType.WALK);
        StyleHandler.ChangeButtonSelection(BusButton, selectedTransportationType == TransportationType.BUS);
    }

    /**
     * Handle the go button click and start routing process
     * 
     * @param event The event of the button click
     */
    @FXML
    private void GoButtonClick(ActionEvent event) {
        // WarningSymbol.setVisible(false);
        boolean error = false;

        // Retrieve postalcode information
        PostCode from = handlePostcodeRetrieval(FromTextField);
        PostCode to = handlePostcodeRetrieval(ToTextField);

        if (error || from == null || to == null) {
            return;
        }

        // Draw routes
        System.out.println("Calculating route from " + from + " to " + to);
        Route route = new Route(from, to, selectedTransportationType, DistType.AERIAL, RouteType.DIRECT);
        routeList.add(route);
        RoutesPane.setVisible(true);
    }

    // TextFields

    /**
     * Handle the from textfield change
     */
    @FXML
    private void TextFieldFromChanged() {

        StyleHandler.DiplayTextFieldError(FromTextField, false);
    }

    /**
     * Handle the to textfield change
     */
    @FXML
    private void TextFieldToChanged() {

        StyleHandler.DiplayTextFieldError(ToTextField, false);
    }

    // Utility functions

    /**
     * Handle the retrieval of postalcode information with error handling and
     * displaying
     * 
     * @param field The textfield to retrieve the postalcode from
     * @return The postalcode object
     */
    private PostCode handlePostcodeRetrieval(TextField field) {
        String fromString = field.getText();
        PostCode postcode = null;
        try {
            postcode = database.retrievePostalCode(fromString);
        } catch (RateLimitExcededException e) {
            // Show error if ratelimit reached
            WarningSymbol.setVisible(true);
        } catch (Exception e) {
            // Show error if postalcodes are not found
            StyleHandler.DiplayTextFieldError(field, true);
            System.out.println(e.getMessage());
        }
        return postcode;
    }

}
