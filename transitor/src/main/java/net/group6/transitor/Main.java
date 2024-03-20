package net.group6.transitor;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX GUI
 */
public class Main extends Application {
    @Override

    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("frontend.fxml"));
        Pane root = fxmlLoader.load();
        Scene scene = new Scene(root, 1360, 800);
        // stage.getIcons().add(new Image(getClass().getResourceAsStream("logo.png")));
        stage.setResizable(false);
        stage.setTitle("INSERT NAME");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        // TODO Load graph from Database
        launch();
    }
}
