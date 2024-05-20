package net.group6.transitor.frontend.uielements.RouteLine;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class RouteLineLabel extends Pane{
    public RouteLineLabel(String text){
        super();

        Label label = new Label();

        this.setStyle("-fx-background-color: ffffffcb; -fx-background-radius: 3px;");
        this.setPrefHeight(16);
        this.setPrefWidth(46);

        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger Bold", 12.0));
        label.setTextAlignment(TextAlignment.CENTER);
        label.setText(text);
        label.setTranslateX(3);
        label.setTranslateY(1);

        this.getChildren().add(label);
    }
}
