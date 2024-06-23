package net.group6.transitor;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main
 * 
 * The Main class is the entry point of the application
 */
public class Main extends Application {
    @Override

    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getClass().getResource("/net/group6/transitor/frontend.fxml"));

        Pane root = fxmlLoader.load();
        Scene scene = new Scene(root, 1360, 800);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        
        stage.setResizable(false);
        stage.setTitle("TRANSITOR");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
