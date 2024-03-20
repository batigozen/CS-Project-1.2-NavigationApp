package net.group6.transitor.frontend;


import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;



import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import net.group6.transitor.frontend.handlers.RouteColor;
import net.group6.transitor.frontend.handlers.StyleHandler;
import net.group6.transitor.frontend.uielements.MapView;
import net.group6.transitor.frontend.uielements.RouteCard;
import javafx.scene.image.Image;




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
        //map.toBack();
        UIPane.getChildren().add(map);

        Circle card = new Circle(20);
        card.setFill(javafx.scene.paint.Color.RED);
        card.setLayoutY(600);
        card.setLayoutX(300);
        map.getChildren().add(card);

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
        card.setLayoutY(600);
        card.setLayoutX(10);
        RoutesPane.getChildren().add(card);
    }

    // TextFields
    @FXML
    private void TextFieldChanged(ActionEvent event) {

    }

}
