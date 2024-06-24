package net.group6.transitor.frontend;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.List;
import java.util.ResourceBundle;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;
import lombok.extern.java.Log;
import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.database.SQLInterface;
import net.group6.transitor.backend.errors.InvalidPostCodeException;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.errors.ServiceDownException;
import net.group6.transitor.backend.logic.ConfigController;
import net.group6.transitor.backend.logic.HopperController;
import net.group6.transitor.backend.logic.Router;
import net.group6.transitor.frontend.handlers.RouteList;
import net.group6.transitor.frontend.handlers.SocioList;
import net.group6.transitor.frontend.handlers.StyleHandler;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.SocioArea.SocioAreaDot;
import net.group6.transitor.utils.CSVExporter;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;
import net.group6.transitor.utils.Sats;
import net.group6.transitor.backend.models.general.PanelType;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig;
import net.group6.transitor.backend.models.routing.RouteConfig.DistanceType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.models.socioeconomic.CalculationType;
import net.group6.transitor.backend.models.socioeconomic.Feature;
import net.group6.transitor.backend.models.socioeconomic.SocioEconomicArea;
import net.group6.transitor.backend.routing.bus_connections.BusNetworkManager;
import net.group6.transitor.backend.socioeconomic.Categorizer;
import net.group6.transitor.backend.socioeconomic.SocioEconomicCalculator;

/**
 * Controller
 * 
 * Controller is the main controller for the frontend of the application
 * 
 * @attribute TransportationType Enum to check which button is selected
 * @attribute DistType Enum to check which button is selected
 * @attribute database The database object
 * @attribute RoutesMap The RoutesMap object
 * @attribute SocioMap The SocioMap object
 * @attribute routeList The route list object
 */
public class Controller implements Initializable {
    // Global Variables
    // ========================================================================================================================
    private TransportType selectedTransportationType = TransportType.BIKE;
    private DistanceType selectedDistanceType = DistanceType.AERIAL;
    private PanelType selectedPanelType = PanelType.ROUTING;
    private CalculationType selectedCalculationType = CalculationType.SINGLE;
    private DataFacade database;
    private List<Feature> features;

    MapView RoutesMap;
    MapView SocioMap;
    RouteList routeList;
    SocioList socioList;

    BusNetworkManager busNetworkManager;

    // UI Elements
    // ===========================================================================================================================

    // Genreal UI Elements
    @FXML
    private Button RoutePlanningButton;

    @FXML
    private Button SocioEconomicMeasureButton;

    @FXML
    private Pane UIPane;

    @FXML
    private Pane ErrorPopUp;

    @FXML
    private Pane InfoPopUp;

    @FXML
    private Pane SettingsPane;

    @FXML
    private Label ErrorLabel;

    @FXML
    private Label InfoLabel;

    // Router UI Elements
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
    private Pane RoutesPane;

    @FXML
    private Pane ControlPane;

    @FXML
    private SVGPath WarningSymbol;

    // Socio UI Elements
    @FXML
    private Pane SocioControlPane;

    @FXML
    private TextField SocioField;

    @FXML
    private Button SingleButton;

    @FXML
    private Button AllButton;

    @FXML
    private Button SocioGoButton;

    // Settings UI Elements
    @FXML
    private ChoiceBox<String> LoggingLevelSetting;

    @FXML
    private ChoiceBox<String> EnvironmentSetting;

    @FXML
    private TextField DevUrlSetting;

    @FXML
    private TextField DevEndpointSetting;

    @FXML
    private TextField DevMethodSetting;

    @FXML
    private TextField DevBodySetting;

    @FXML
    private TextField DevDatabaseSetting;

    @FXML
    private TextField ProdUrlSetting;

    @FXML
    private TextField ProdEndpointSetting;

    @FXML
    private TextField ProdMethodSetting;

    @FXML
    private TextField ProdBodySetting;

    @FXML
    private TextField ProdDatabaseSetting;

    @FXML
    private ChoiceBox<String> AlgorithmSetting;

    @FXML
    private ChoiceBox<String> HeuristicSetting;

    @FXML
    private TextField BusStopRadiusSetting;

    @FXML
    private TextField WalkingSpeedSetting;

    @FXML
    private TextField CyclingSpeedSetting;

    @FXML
    private TextField BusSpeedSetting;

    @FXML
    private TextField DailyRateSetting;

    @FXML
    private TextField HourlyRateSetting;

    @FXML
    private TextField MinuteRateSetting;

    @FXML
    private TextField FiveSecondRateSetting;

    @FXML
    private TextField ConnectionTimeoutSetting;

    @FXML
    private TextField ReadTimeoutSetting;

    @FXML
    private Pane ResultsPane;

    @FXML
    private Label MaxLabel;

    @FXML
    private Label MinLabel;

    @FXML
    private Label AvgLabel;

    @FXML
    private Label SDLabel;

    @FXML
    private Label MinPostLabel;

    @FXML
    private Label MaxPostLabel;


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
        showInfo("Initializing config...");
        Config config = null;
        try {
            config = ConfigController.getConfig();
        } catch (Exception e) {
            Logger.printStackTrace(e);
            config = null;
        }

        // Check if config is loaded
        if (config == null) {
            showError("Error in loading config.");
            return;
        }

        // Initialize RoutesMap
        showInfo("Initializing RoutesMap...");
        RoutesMap = new MapView(config.map.img);
        SocioMap = new MapView(config.map.img);
        routeList = new RouteList(RoutesMap, RoutesPane);
        socioList = new SocioList(SocioMap);
        UIPane.getChildren().addAll(SocioMap, RoutesMap);
        SocioMap.setVisible(false);

        disableControls(true);

        Task<DataFacade> initDatabase = new Task<DataFacade>() {
            @Override
            protected DataFacade call() throws Exception {
                showInfo("Initializing database...");
                database = DataFacade.getInstance();
                return database;
            }
        };

        initDatabase.setOnSucceeded(event -> {
            disableControls(false);

            busNetworkManager = new BusNetworkManager(database.getPostcodesDataSource());

            showInfo("Initializing bus routing engine...");
            Logger.debug("Initilizing bus network manager");


            if (busNetworkManager.isCached()) {
                busNetworkManager.load();
            } else {
                try {
                    busNetworkManager.init(SQLInterface.readTrips(database.getPostcodesDataSource()),
                            SQLInterface.readStopTimes(database.getPostcodesDataSource()),
                            SQLInterface.readStops(database.getPostcodesDataSource()),
                            SQLInterface.readBusRoutes(database.getPostcodesDataSource()));
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            Logger.debug("Initilizing features");

            showInfo("Initializing features...");
            try {
                features = database.readFeatures();
            } catch (SQLException e) {
                e.printStackTrace();
            }


        });

        initDatabase.setOnFailed(event -> {
            Platform.runLater(() -> {
                Throwable e = initDatabase.getException();
                showError(e.getMessage());
                Logger.printStackTrace(e);
            });
        });

        new Thread(initDatabase).start();

        // Initialize Graph Hopper
        showInfo("Initializing routing engine...");
        try {
            HopperController.getHopper(config);
        } catch (Exception e) {
            showError("Error in starting RoutesMap engine.");
            Logger.printStackTrace(e);
        }

        setSettingsPage();

        // System.out.println(new Experiments(100, "dijkstra").runExperiment());
        // System.out.println(new Experiments(100, "astar").runExperiment());

    }

    // UI Handlers
    // ============================================================================================================================
    // Buttons

    /**
     * Handle the route planning button click
     */
    @FXML
    private void RoutePlanningButtonClick() {
        if (selectedPanelType == PanelType.ROUTING) {
            return;
        }
        selectedPanelType = PanelType.ROUTING;
        updateButtonStyle();
        ControlPane.setVisible(true);
        SocioControlPane.setVisible(false);
        SocioMap.setVisible(false);
        RoutesMap.setVisible(true);
        RoutesMap.setTranslateX(SocioMap.getTranslateX());
        RoutesMap.setTranslateY(SocioMap.getTranslateY());
        RoutesMap.setScaleX(SocioMap.getScaleX());
        RoutesMap.setScaleY(SocioMap.getScaleY());
        ResultsPane.setVisible(false);
        if (routeList.getRouteList().size() > 0) {
            RoutesPane.setVisible(true);
        } else {
            RoutesPane.setVisible(false);
        }
    }

    /**
     * Handle the socio economic measure button click
     */
    @FXML
    private void SocioEconomicMeasureButtonClick() {
        if (selectedPanelType == PanelType.SOCIOECONOMIC) {
            return;
        }
        selectedPanelType = PanelType.SOCIOECONOMIC;
        updateButtonStyle();
        ControlPane.setVisible(false);
        RoutesPane.setVisible(false);
        SocioControlPane.setVisible(true);
        SocioMap.setVisible(true);
        RoutesMap.setVisible(false);
        SocioMap.setTranslateX(RoutesMap.getTranslateX());
        SocioMap.setTranslateY(RoutesMap.getTranslateY());
        SocioMap.setScaleX(RoutesMap.getScaleX());
        SocioMap.setScaleY(RoutesMap.getScaleY());
        if (socioList.getSocioList().size() > 0) {
            ResultsPane.setVisible(true);
        } else {
            ResultsPane.setVisible(false);
        }
        
    }

    /**
     * Handle the single button click
     */
    @FXML
    private void SingleButtonClick() {
        selectedCalculationType = CalculationType.SINGLE;
        SocioField.setDisable(false);
        updateButtonStyle();
    }

    /**
     * Handle the all button click
     */
    @FXML
    private void AllButtonClick() {
        selectedCalculationType = CalculationType.ALL;
        SocioField.setDisable(true);
        updateButtonStyle();
    }

    /**
     * Handle the bike button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void BikeButtonClick(ActionEvent event) {
        selectedTransportationType = TransportType.BIKE;
        updateButtonStyle();
    }

    /**
     * Handle the walk button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void WalkButtonClick(ActionEvent event) {
        selectedTransportationType = TransportType.WALK;
        updateButtonStyle();
    }

    /**
     * Handle the bus button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void BusButtonClick(ActionEvent event) {
        selectedTransportationType = TransportType.BUS;
        updateButtonStyle();
    }

    /**
     * Handle the AerialDistance button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void AerialDistanceButtonClick(ActionEvent event) {
        selectedDistanceType = DistanceType.AERIAL;
        updateButtonStyle();
    }

    /**
     * Handle the RoutedDistance button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void RoutedDistanceButtonClick(ActionEvent event) {
        selectedDistanceType = DistanceType.ACTUAL;
        updateButtonStyle();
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
    private void updateButtonStyle() {
        StyleHandler.ChangeButtonSelection(BikeButton, selectedTransportationType == TransportType.BIKE);
        StyleHandler.ChangeButtonSelection(WalkButton, selectedTransportationType == TransportType.WALK);
        StyleHandler.ChangeButtonSelection(BusButton, selectedTransportationType == TransportType.BUS);
        StyleHandler.ChangeButtonSelection(AerialDistanceButton, selectedDistanceType == DistanceType.AERIAL);
        StyleHandler.ChangeButtonSelection(RoutedDistanceButton, selectedDistanceType == DistanceType.ACTUAL);
        StyleHandler.ChangeButtonSelection(RoutePlanningButton, selectedPanelType == PanelType.ROUTING);
        StyleHandler.ChangeButtonSelection(SocioEconomicMeasureButton, selectedPanelType == PanelType.SOCIOECONOMIC);
        StyleHandler.ChangeButtonSelection(SingleButton, selectedCalculationType == CalculationType.SINGLE);
        StyleHandler.ChangeButtonSelection(AllButton, selectedCalculationType == CalculationType.ALL);
    }

    /**
     * Handle the go button click and start routing process
     * 
     * //@param The event of the button click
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

                // Start Time
                LocalTime startTime = LocalTime.now();

                RouteConfig routeConfig = new RouteConfig(from, to, selectedTransportationType, selectedDistanceType,
                        RouteType.INDIRECT, startTime);

                // Calculate Route
                Router router = new Router(database);
                Route route = router.computeRoute(routeConfig, busNetworkManager);

                return route;
            }
        };

        routeCalculationTask.setOnSucceeded(event -> {
            Route route = routeCalculationTask.getValue();
            if (route != null) {
                routeList.addRoute(route);
                RoutesPane.setVisible(true);
            } else {
                showError("No route found");
                Logger.error("No route found. Route info: " + route);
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

    /**
     * Handle the socio economic measure button click and start the calculation
     */
    @FXML
    private void SocioGoButtonClick() {
        ResultsPane.setVisible(false);
        Categorizer.addWeights(features);
        // WarningSymbol.setVisible(false);

        // disableControls(true);
        //socioList.clear();

        Task<SocioEconomicArea> socioCalculationTask = new Task<SocioEconomicArea>() {
            @Override
            protected SocioEconomicArea call() throws Exception {
                SocioEconomicCalculator calculator = new SocioEconomicCalculator(database, busNetworkManager);
                    PostCode postcode = handlePostcodeRetrieval(SocioField);

                    if (postcode == null) {
                        return null;
                    }

                    double accessibility = calculator.getAccessibility(postcode, features);
                    SocioEconomicArea socio = new SocioEconomicArea(postcode, accessibility);
                    return socio;
            }
        };

        socioCalculationTask.setOnSucceeded(event -> {
            SocioEconomicArea socio = socioCalculationTask.getValue();
            if (socio != null) {
                socioList.addShow(socio);
            } else {
                showError("No socio economic measure found");
                Logger.error("No socio economic measure found. Postcode info: " + socio);
            }
            // disableControls(false);
        });

        socioCalculationTask.setOnFailed(event -> {
            Platform.runLater(() -> {
                Throwable e = socioCalculationTask.getException();
                Logger.printStackTrace(e);
                showError("Error when calculating socio economic measure.");
                // disableControls(false);
            });
        });

        Task<List<SocioEconomicArea>> socioCalculationAllTask = new Task<List<SocioEconomicArea>>() {
            @Override
            protected List<SocioEconomicArea> call() throws Exception {
                SocioEconomicCalculator calculator = new SocioEconomicCalculator(database, busNetworkManager);
                List<SocioEconomicArea> socioEcoList = new LinkedList<SocioEconomicArea>();
                List<PostCode> postcodes = database.readAllPostCodes();
                for (PostCode postcode : postcodes) {
                    double accessibility = calculator.getAccessibility(postcode, features);
                    SocioEconomicArea socio = new SocioEconomicArea(postcode, accessibility);
                    socioEcoList.add(socio);
                }

                return socioEcoList;
            }
        };

        socioCalculationAllTask.setOnSucceeded(event -> {
            List<SocioEconomicArea> socio = socioCalculationAllTask.getValue();

            if (!(socio.isEmpty())) {
                double max = 0;
                double min = Double.MAX_VALUE;
                SocioEconomicArea maxArea = null;
                SocioEconomicArea minArea = null;
                for (SocioEconomicArea s : socio) {
                    if (s.getScore() > max) {
                        max = s.getScore();
                        maxArea = s;
                    }

                    if (s.getScore() < min) {
                        min = s.getScore();
                        minArea = s;
                    }
                }

                SocioAreaDot.setMaxScore(max);
                SocioAreaDot.setMinScore(min);
                MaxLabel.setText(Math.round(max * 1000.0) / 1000.0 + "");
                MinLabel.setText(Math.round(min * 1000.0) / 1000.0 + "");
                MaxPostLabel.setText(maxArea.getPostCode().getPostalCode());
                MinPostLabel.setText(minArea.getPostCode().getPostalCode());
                AvgLabel.setText(Math.round(Sats.calculateMean(socio) * 1000.0) / 1000.0 + "");
                SDLabel.setText(Math.round(Sats.calculateStandardDeviation(socio) * 1000.0) / 1000.0 + "");
                ResultsPane.setVisible(true);
                for (SocioEconomicArea s : socio) {
                    socioList.add(s);
                }

                CSVExporter.exportSocioEconomicAreasToCsv("socioeconomic_areas.csv", socio);
            } else {
                showError("No socio economic measure found");
                Logger.error("No socio economic measure found. Postcode info: " + socio);
            }
            // disableControls(false);
        });

        socioCalculationAllTask.setOnFailed(event -> {
            Platform.runLater(() -> {
                Throwable e = socioCalculationTask.getException();
                Logger.printStackTrace(e);
                showError("Error when calculating socio economic measure.");
                // disableControls(false);
            });
        });



        if (selectedCalculationType == CalculationType.SINGLE) {
            new Thread(socioCalculationTask).start();
        } else {
            new Thread(socioCalculationAllTask).start();
        }
        
    }

    // TextFields

    @FXML
    private void TextFieldSocioChanged(KeyEvent event) {
        StyleHandler.DiplayTextFieldError(SocioField, false);
        EnterPressed(event);
    }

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

    /**
     * Start routing when the enter key is pressed in the text field
     */
    private void EnterPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER && selectedPanelType == PanelType.ROUTING) {
            GoButtonClick();
        } else if (event.getCode() == KeyCode.ENTER && selectedPanelType == PanelType.SOCIOECONOMIC) {
            SocioGoButtonClick();
        }
    }

    /**
     * Handle settings button click
     */
    @FXML
    private void openSettingsPage() {
        updateSettingsPage();
        SettingsPane.setVisible(true);
    }

    /**
     * Handle close settings button click
     */
    @FXML
    private void closeSettingsPage() {
        SettingsPane.setVisible(false);
    }

    /**
     * Handle save settings button click
     * 
     * @param event The event of the button click
     */
    @FXML
    private void saveSettings(ActionEvent event) {
        saveSettings();
    }

    /**
     * Handle reset settings button click
     */
    @FXML
    private void resetSettings() {
        updateSettingsPage();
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
            if (errormsg.length() > 32) {
                double width = 10 + 10 * errormsg.length();
                ErrorPopUp.setPrefWidth(width);
                ErrorPopUp.setTranslateX(310 - (width));
            } else {
                ErrorPopUp.setTranslateX(0);
                ErrorPopUp.setPrefWidth(310);
            }
            ErrorPopUp.setVisible(true);

            FadeTransition ft = new FadeTransition(Duration.millis(9000), ErrorPopUp);
            ft.setFromValue(1.0);
            ft.setToValue(0);
            ft.setCycleCount(0);
            ft.play();
        });
    }

    private void showInfo(String infoMessage) {
        Platform.runLater(() -> {
            InfoLabel.setText(infoMessage);
            if (infoMessage.length() > 39) {
                double width = 10 + 10 * infoMessage.length();
                InfoPopUp.setPrefWidth(width);
                InfoPopUp.setTranslateX(310 - (width));
            } else {
                InfoPopUp.setTranslateX(0);
                InfoPopUp.setPrefWidth(310);
            }
            InfoPopUp.setVisible(true);

            FadeTransition ft = new FadeTransition(Duration.millis(9000), InfoPopUp);
            ft.setFromValue(1.0);
            ft.setToValue(0);
            ft.setCycleCount(0);
            ft.play();
        });
    }

    /**
     * Method to disable all the controls
     */
    private void disableControls(boolean enabled) {

        for (Node node : SocioControlPane.getChildren()) {
            if (!(node instanceof Label)) {
                node.setDisable(enabled);
            }
        }

        for (Node node : ControlPane.getChildren()) {
            if (!(node instanceof Label)) {
                node.setDisable(enabled);
            }
        }

        if (enabled) {
            GoButton.setText("...");
            SocioGoButton.setText("...");
        } else {
            GoButton.setText("Go");
            SocioGoButton.setText("Go");
        }

        RoutePlanningButton.setDisable(enabled);
        SocioEconomicMeasureButton.setDisable(enabled);
    }

    /**
     * Method to set up the settings page
     */
    private void setSettingsPage() {
        String logLevels[] = { "0", "1", "2", "3", "4", "5" };
        String envs[] = { "prod", "dev" };
        String algorithms[] = { "dijkstra", "astar" };
        String heuristics[] = { "manhattan", "chebyshev", "euclidean" };

        LoggingLevelSetting.setItems(FXCollections.observableArrayList(logLevels));
        EnvironmentSetting.setItems(FXCollections.observableArrayList(envs));
        AlgorithmSetting.setItems(FXCollections.observableArrayList(algorithms));
        HeuristicSetting.setItems(FXCollections.observableArrayList(heuristics));

        updateSettingsPage();
    }

    /**
     * Handle updating the settings page from the config
     */
    private void updateSettingsPage() {
        Config config = ConfigController.getConfig();

        LoggingLevelSetting.setValue(Integer.toString(config.loggingLevel));
        EnvironmentSetting.setValue(config.environment);

        DevUrlSetting.setText(config.dev.api.url);
        DevEndpointSetting.setText(config.dev.api.endpoint);
        DevMethodSetting.setText(config.dev.api.method);
        DevBodySetting.setText(config.dev.api.body);

        DevDatabaseSetting.setText(config.dev.database.path);

        ProdUrlSetting.setText(config.prod.api.url);
        ProdEndpointSetting.setText(config.prod.api.endpoint);
        ProdMethodSetting.setText(config.prod.api.method);
        ProdBodySetting.setText(config.prod.api.body);

        ProdDatabaseSetting.setText(config.prod.database.path);

        AlgorithmSetting.setValue(config.calculator.algorithm);
        HeuristicSetting.setValue(config.calculator.heuristic);
        BusStopRadiusSetting.setText(Double.toString(config.calculator.busStopRadius));
        WalkingSpeedSetting.setText(Double.toString(config.calculator.walkingSpeed));
        CyclingSpeedSetting.setText(Double.toString(config.calculator.cyclingSpeed));
        BusSpeedSetting.setText(Double.toString(config.calculator.busSpeed));

        DailyRateSetting.setText(Integer.toString(config.rateLimit.dailyCapacity));
        HourlyRateSetting.setText(Integer.toString(config.rateLimit.hourlyCapacity));
        MinuteRateSetting.setText(Integer.toString(config.rateLimit.minuteCapacity));
        FiveSecondRateSetting.setText(Integer.toString(config.rateLimit.fiveSecondCapacity));

        ConnectionTimeoutSetting.setText(Integer.toString(config.connectionTimeout.connectTimeout));
        ReadTimeoutSetting.setText(Integer.toString(config.connectionTimeout.readTimeout));
    }

    /**
     * Handle saving the settings to the config
     */
    private void saveSettings() {
        Config config = ConfigController.getConfig();

        config.loggingLevel = Integer.parseInt((String) LoggingLevelSetting.getValue());
        config.environment = (String) EnvironmentSetting.getValue();

        config.dev.api.url = DevUrlSetting.getText();
        config.dev.api.endpoint = DevEndpointSetting.getText();
        config.dev.api.method = DevMethodSetting.getText();
        config.dev.api.body = DevBodySetting.getText();

        config.dev.database.path = DevDatabaseSetting.getText();

        config.prod.api.url = ProdUrlSetting.getText();
        config.prod.api.endpoint = ProdEndpointSetting.getText();
        config.prod.api.method = ProdMethodSetting.getText();
        config.prod.api.body = ProdBodySetting.getText();

        config.prod.database.path = ProdDatabaseSetting.getText();

        config.calculator.algorithm = (String) AlgorithmSetting.getValue();
        config.calculator.heuristic = (String) HeuristicSetting.getValue();
        config.calculator.busStopRadius = Double.parseDouble(BusStopRadiusSetting.getText());
        config.calculator.walkingSpeed = Double.parseDouble(WalkingSpeedSetting.getText());
        config.calculator.cyclingSpeed = Double.parseDouble(CyclingSpeedSetting.getText());
        config.calculator.busSpeed = Double.parseDouble(BusSpeedSetting.getText());

        config.rateLimit.dailyCapacity = Integer.parseInt(DailyRateSetting.getText());
        config.rateLimit.minuteCapacity = Integer.parseInt(MinuteRateSetting.getText());
        config.rateLimit.fiveSecondCapacity = Integer.parseInt(FiveSecondRateSetting.getText());

        config.connectionTimeout.connectTimeout = Integer.parseInt(ConnectionTimeoutSetting.getText());
        config.connectionTimeout.readTimeout = Integer.parseInt(ReadTimeoutSetting.getText());

        try {
            ConfigController.saveConfig(config);
        } catch (Exception e) {
            showError("Error in saving config.");
            Logger.printStackTrace(e);
        }
    }
}
