package net.group6.transitor.frontend.uielements;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import net.group6.transitor.backend.models.Route;
import net.group6.transitor.frontend.handlers.RouteColor;

public class RouteCard extends Pane {
    public RouteCard(Route route) {
        super();

        setCardStyle();
        String color = RouteColor.getColorByID(route.getId());

        Node circle = createCircle(color);

        if (route.getType().equals("bike")) {
            Node bikeIcon = createBikeIcon();
            this.getChildren().add(bikeIcon);
        } else if (route.getType().equals("walk")) {
            Node walkIcon = createWalkIcon();
            this.getChildren().add(walkIcon);
        }

        if (route.getDistType().equals("aerial")) {
            Label label = createDistanceTypeLabel("Aerial Distance");
            this.getChildren().add(label);
        } else if (route.getDistType().equals("routed")) {
            Label label = createDistanceTypeLabel("Routed Distance");
            this.getChildren().add(label);
        }

        Label minLabel = createMinutesLabel(route.getDuration());
        Label kmLabel = createKMLabel(route.getDistance());

        this.getChildren().addAll(circle, minLabel, kmLabel);

    }

    private void setCardStyle() {
        this.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10px; -fx-border-width: 1px; -fx-border-color: #d1d1d1; -fx-border-radius: 10px;");
        this.setPrefWidth(310);
        this.setPrefHeight(60);
    }

    private Label createDistanceTypeLabel(String text) {
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger Bold", 15.0));
        label.setLayoutX(110);
        label.setLayoutY(10);
        label.setText(text);
        return label;
    }

    private Label createMinutesLabel(double minutes) {
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger", 15.0));
        label.setLayoutX(110);
        label.setLayoutY(30);
        label.setText(minutes + " minutes");
        return label;
    }

    private Label createKMLabel(double km) {
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger", 18.0));
        label.setLayoutX(230);
        label.setLayoutY(20);
        label.setText(km + " km");
        return label;
    }

    private Pane createCircle(String color) {
        Pane circle = new Pane();
        circle.setPrefHeight(20);
        circle.setPrefWidth(20);
        circle.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10;");

        circle.setLayoutX(20);
        circle.setLayoutY(20);

        return circle;
    }

    private Group createBikeIcon() {
        Group group = new Group();
        SVGPath head = new SVGPath();
        SVGPath body = new SVGPath();
        SVGPath wheel = new SVGPath();
        SVGPath wheel2 = new SVGPath();

        head.setContent("M320,128a31.89,31.89,0,0,0,32-32.1A31.55,31.55,0,0,0,320.2,64a32,32,0,1,0-.2,64Z");
        body.setContent(
                "M367.55,192H323.79a4,4,0,0,1-3.51-2.08l-31.74-58.17h0A31,31,0,0,0,239.16,124h0L169.3,194.4a32.56,32.56,0,0,0-9.3,22.4c0,17.4,12.6,23.6,18.5,27.1C207,260.32,227.07,272.33,238.08,279a4,4,0,0,1,1.92,3.41v69.12c0,8.61,6.62,16,15.23,16.43A16,16,0,0,0,272,352V266a16,16,0,0,0-6.66-13l-37-26.61a4,4,0,0,1-.58-6l42-44.79a4,4,0,0,1,6.42.79L298,215.77A16,16,0,0,0,312,224h56a16,16,0,0,0,16-16.77C383.58,198.62,376.16,192,367.55,192Z");
        wheel.setContent(
                "M388,448a92,92,0,1,1,92-92A92.1,92.1,0,0,1,388,448Zm0-152a60,60,0,1,0,60,60A60.07,60.07,0,0,0,388,296Z");
        wheel2.setContent(
                "M388,448a92,92,0,1,1,92-92A92.1,92.1,0,0,1,388,448Zm0-152a60,60,0,1,0,60,60A60.07,60.07,0,0,0,388,296Z");

        head.setScaleX(0.1);
        head.setScaleY(0.1);
        body.setScaleX(0.1);
        body.setScaleY(0.1);
        wheel.setScaleX(0.1);
        wheel.setScaleY(0.1);
        wheel2.setScaleX(0.1);
        wheel2.setScaleY(0.1);

        head.setLayoutX(-239);
        head.setLayoutY(-82);
        body.setLayoutX(-195);
        body.setLayoutY(-213);
        wheel.setLayoutX(-326);
        wheel.setLayoutY(-316);
        wheel2.setLayoutX(-300);
        wheel2.setLayoutY(-316);

        group.getChildren().add(head);
        group.getChildren().add(body);
        group.getChildren().add(wheel);
        group.getChildren().add(wheel2);

        return group;
    }

    private Group createWalkIcon() {
        Group group = new Group();
        SVGPath head = new SVGPath();
        SVGPath body = new SVGPath();

        head.setScaleX(0.08);
        head.setScaleY(0.08);
        body.setScaleX(0.08);
        body.setScaleY(0.08);

        head.setLayoutX(-203);
        head.setLayoutY(-333);
        body.setLayoutX(-482);
        body.setLayoutY(-566);

        group.getChildren().add(head);
        group.getChildren().add(body);

        return group;
    }

}
