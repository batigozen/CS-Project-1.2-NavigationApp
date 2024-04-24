package net.group6.transitor.frontend;

import java.io.InputStream;
import java.io.FileNotFoundException;
import java.net.URL;
import java.util.ResourceBundle;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.graphhopper.GraphHopper;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;
import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.errors.InvalidPostCodeException;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.errors.ServiceDownException;
import net.group6.transitor.backend.logic.HopperController;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.backend.models.RouteConfig;
import net.group6.transitor.frontend.handlers.RouteList;
import net.group6.transitor.frontend.handlers.StyleHandler;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;

import net.group6.transitor.backend.models.RouteConfig.TransportationType;
import net.group6.transitor.backend.models.RouteConfig.DistType;
import net.group6.transitor.backend.models.RouteConfig.RouteType;

/**
 * Controller
 * 
 * Controller is the main controller for the frontend of the application
 * 
 * @attribute TransportationType Enum to check which button is selected
 * @attribute DistType Enum to check which button is selected
 * @attribute database The database object
 * @attribute map The map object
 * @attribute routeList The route list object
 */
public class Controller implements Initializable {
    // Global Variables
    // ========================================================================================================================
    private TransportationType selectedTransportationType = TransportationType.BIKE;
    private DistType selectedDistanceType = DistType.AERIAL;
    private DataFacade database;
    private Config config;
    private GraphHopper hopper;

    MapView map;
    RouteList routeList;

    // UI Elements
    // ===========================================================================================================================
    @FXML
    private Button AerialDistanceButton;

    @FXML
    private Button RoutedDistanceButton;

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
    private Pane ControlPane;

    @FXML
    private Pane ErrorPopUp;

    @FXML
    private SVGPath WarningSymbol;

    @FXML
    private Label ErrorLabel;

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
        // Initialize Config
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        try (InputStream is = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("net/group6/transitor/config.yaml")) {
            if (is == null) {
                throw new FileNotFoundException("Resource not found: net/group6/transitor/frontend/config.yaml");
            }
            config = mapper.readValue(is, Config.class);
        } catch (Exception e) {
            config = null;
            Logger.printStackTrace(e);
        }

        // Initiate logger setting global log level from config
        new Logger(config.loggingLevel);

        // Initialize Map
        map = new MapView(config.map.img);
        routeList = new RouteList(map, RoutesPane, config);
        UIPane.getChildren().add(map);

        // Check if config is loaded
        if (config != null) {
            // Initialize Database
            try {
                database = new DataFacade(config);
            } catch (Exception e) {
                // Show error message on GUI
                showError(e.getMessage());
                Logger.printStackTrace(e);
                ;
            }

            // Initialize Graph Hopper -> TODO: Move this to a separate thread
            try {
                hopper = HopperController.getHopper(config);
            } catch (Exception e) {
                showError("Error in starting map enginge.");
                Logger.printStackTrace(e);
            }

        } else {
            // Show error message on GUI
            showError("Config file not configured properly");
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
     * Handle the AerialDistance button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void AerialDistanceButtonClick(ActionEvent event) {
        selectedDistanceType = DistType.AERIAL;
        updateButtondStyle();
    }

    /**
     * Handle the RoutedDistance button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void RoutedDistanceButtonClick(ActionEvent event) {
        selectedDistanceType = DistType.ACTUAL;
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
        ErrorPopUp.setVisible(false);

        routeList.clear();
    }

    /**
     * Update the button style
     */
    private void updateButtondStyle() {
        StyleHandler.ChangeButtonSelection(BikeButton, selectedTransportationType == TransportationType.BIKE);
        StyleHandler.ChangeButtonSelection(WalkButton, selectedTransportationType == TransportationType.WALK);
        StyleHandler.ChangeButtonSelection(BusButton, selectedTransportationType == TransportationType.BUS);
        StyleHandler.ChangeButtonSelection(AerialDistanceButton, selectedDistanceType == DistType.AERIAL);
        StyleHandler.ChangeButtonSelection(RoutedDistanceButton, selectedDistanceType == DistType.ACTUAL);
    }

    /**
     * Handle the go button click and start routing process
     * 
     * @param event The event of the button click
     */
    @FXML
    private void GoButtonClick() {
        // WarningSymbol.setVisible(false);

        // disableControls(true);

        RoutesPane.setVisible(true);

        Task<Route> routeCalculationTask = new Task<Route>() {
            @Override
            protected Route call() throws Exception {
                PostCode from = handlePostcodeRetrieval(FromTextField);
                PostCode to = handlePostcodeRetrieval(ToTextField);

                if (from == null || to == null) {
                    return null;
                }

                RouteConfig routeConfig = new RouteConfig(from, to, selectedTransportationType, selectedDistanceType,
                        RouteType.DIRECT);
                return new Route(routeConfig, config);
            }
        };

        // Set up handlers for success or failure
        routeCalculationTask.setOnSucceeded(event -> {
            Route route = routeCalculationTask.getValue();
            if (route != null) {
                routeList.add(route);
                RoutesPane.setVisible(true);
            }
            // disableControls(false);
        });

        routeCalculationTask.setOnFailed(event -> {
            Platform.runLater(() -> {
                Throwable e = routeCalculationTask.getException();
                if (e instanceof NoRouteFoundException) {
                    Logger.printStackTrace(e);
                    showError("No route found.");
                } else {
                    Logger.printStackTrace(e);
                    showError("Error when calculating route.");

                }
                // disableControls(false);
            });
        });

        new Thread(routeCalculationTask).start();
    }

    // TextFields

    /**
     * Handle the from textfield change
     */
    @FXML
    private void TextFieldFromChanged(KeyEvent event) {
        StyleHandler.DiplayTextFieldError(FromTextField, false);
        EnterPressed(event);
    }

    /**
     * Handle the to textfield change
     */
    @FXML
    private void TextFieldToChanged(KeyEvent event) {
        StyleHandler.DiplayTextFieldError(ToTextField, false);
        EnterPressed(event);
    }

    private void EnterPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            GoButtonClick();
        }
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
        String fromString = field.getText().toUpperCase();
        PostCode postcode = null;

        try {
            postcode = database.retrievePostalCode(fromString);
        } catch (RateLimitExcededException e) {
            // Show error if ratelimit reached
            WarningSymbol.setVisible(true);
            showError("Rate Limited");
            disableControls(false);
        } catch (PostcodeNotFoundException e) {
            // Show error if postalcodes are not found
            Logger.printStackTrace(e);
            ;
            StyleHandler.DiplayTextFieldError(field, true);
            showError("Invalid Postal Code");
            disableControls(false);

        } catch (ServiceDownException e) {
            Logger.printStackTrace(e);
            ;
            Logger.error(e.getMessage());
            StyleHandler.DiplayTextFieldError(field, true);
            showError("API Service Down");
            disableControls(false);

        } catch (InvalidPostCodeException e) {
            // Show error if postalcodes are not found
            Logger.printStackTrace(e);
            ;
            StyleHandler.DiplayTextFieldError(field, true);
            showError("Invalid Postal Code");
            disableControls(false);
        } catch (Exception e) {
            // Show error if postalcodes are not found
            Logger.printStackTrace(e);
            ;
            StyleHandler.DiplayTextFieldError(field, true);
            showError("Exception occurred. Check trace.");
            disableControls(false);
        }
        return postcode;
    }

    /**
     * Show an error message on the GUI for a short period of time
     * 
     * @param errormsg The error message to display
     */
    private void showError(String errormsg) {
        Platform.runLater(() -> {
            ErrorLabel.setText("Error: " + errormsg);
            ErrorPopUp.setVisible(true);

            FadeTransition ft = new FadeTransition(Duration.millis(9000), ErrorPopUp);
            ft.setFromValue(1.0);
            ft.setToValue(0);
            ft.setCycleCount(0);
            ft.setAutoReverse(true);
            ft.play();
        });
    }

    private void disableControls(boolean enabled) {

        for (Node node : ControlPane.getChildren()) {
            if (!(node instanceof Label)) {
                node.setDisable(enabled);
            }
        }

        if (enabled) {
            GoButton.setText("...");
        } else {
            GoButton.setText("Go");
        }
    }

}
