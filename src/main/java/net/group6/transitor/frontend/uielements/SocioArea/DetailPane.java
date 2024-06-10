package net.group6.transitor.frontend.uielements.SocioArea;

import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class DetailPane extends Pane{
    public DetailPane(String score, String rank){
        super();

        Label scoreLabel = new Label();
        Label rankLabel = new Label();


        this.setStyle("-fx-background-color: ffffffcb; -fx-background-radius: 3px;");
        this.setPrefHeight(36);
        this.setPrefWidth(100);

        scoreLabel.setTextFill(Color.BLACK);
        scoreLabel.setFont(new Font("Frutiger Bold", 12.0));
        scoreLabel.setText("Score: " + score);
        scoreLabel.setTranslateX(3);
        scoreLabel.setTranslateY(1);

        rankLabel.setTextFill(Color.BLACK);
        rankLabel.setFont(new Font("Frutiger Bold", 12.0));
        rankLabel.setText("Rank: " + rank);
        rankLabel.setTranslateX(3);
        rankLabel.setTranslateY(21);

        this.getChildren().addAll(scoreLabel,rankLabel);
    }
}
