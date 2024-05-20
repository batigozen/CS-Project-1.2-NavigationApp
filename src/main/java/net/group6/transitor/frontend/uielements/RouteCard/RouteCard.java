package net.group6.transitor.frontend.uielements.RouteCard;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.KeyValue;
import javafx.util.Duration;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import net.group6.transitor.backend.routing.DistanceCalculator;
import net.group6.transitor.frontend.handlers.RouteColor;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig.DistanceType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;

/**
 * RouteCard
 * 
 * RouteCard is a javafx node that displays informations about the route,
 * like, distance, duration, type, distance type, the route's color
 * 
 * @attribute route The route to display
 */
public class RouteCard extends Pane {

    private Route route;
    private RouteCardInfo info;
    private boolean showinfo = false;
    
    /**
     * Constructor for RouteCard
     * 
     * @param route Route object
     */
    public RouteCard(Route route) {
        super();
        this.route = route;
        setCardStyle(route.size());
        String color = RouteColor.getColorByID(route.getRouteId());

        Node circle = createCircle(color);

        if (route.getTransportType().equals(TransportType.BIKE)) {
            Node bikeIcon = createBikeIcon();
            this.getChildren().add(bikeIcon);
        } else if (route.getTransportType().equals(TransportType.WALK)) {
            Node walkIcon = createWalkIcon();
            this.getChildren().add(walkIcon);
        } else if (route.getTransportType().equals(TransportType.BUS)) {
            Node busIcon = createBusIcon();
            this.getChildren().add(busIcon);
        }

        if (route.getDistanceType() == DistanceType.AERIAL) {
            Label label = createDistanceTypeLabel("Aerial Distance");
            this.getChildren().add(label);
        } else if (route.getDistanceType() == DistanceType.ACTUAL) {
            Label label = createDistanceTypeLabel("Routed Distance");
            this.getChildren().add(label);
        }

        if (route.getRouteType() == RouteType.DIRECT) {
            Label label = createRouteTypeLabel("DIRECT");
            this.getChildren().add(label);
        } else if (route.getRouteType() == RouteType.INDIRECT) {
            Label label = createRouteTypeLabel("INDIRECT");
            this.getChildren().add(label);
        }

        Label minLabel = createMinutesLabel(route.getDuration());
        Label kmLabel = createKMLabel(route.getDistance());

        Label psLabel = createPostCodeLabel(getFormatedPostCode(route));

        RouteCardMiniView miniView = new RouteCardMiniView(route);
        info = new RouteCardInfo(route);
        info.setLayoutY(70);
        info.setVisible(false);

        this.getChildren().addAll(circle, minLabel, kmLabel, psLabel, miniView, info);

    }

    private String getFormatedPostCode(Route route) {
        PostCode from = route.getFromCode();
        PostCode to = route.getToCode();
        String fromStr = from.getPostalCode();
        String toStr = to.getPostalCode();
        return fromStr + " - " + toStr;
    }

    /**
     * Method for setting the card's style and size
     */
    private void setCardStyle(int size) {
        this.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10px; -fx-border-width: 1px; -fx-border-color: #d1d1d1; -fx-border-radius: 10px;");
        this.setCursor(Cursor.HAND);
        this.setPrefWidth(310);
        this.setPrefHeight(70);
        
    }

    /**
     * Method for creating the distance type label on the route card
     * 
     * @param text Distance type as a string
     * @return Formated label node
     */
    private Label createDistanceTypeLabel(String text) {
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger Bold", 15.0));
        label.setLayoutX(110);
        label.setLayoutY(10);
        label.setText(text);
        return label;
    }

    /**
     * Method for creating the minutes label on the route card
     * 
     * @param seconds Seconds as a double
     * @return Formated label node
     */
    private Label createMinutesLabel(double seconds) {
        String minutes = DistanceCalculator.convertTimeSeconds(seconds);
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger", 15.0));
        label.setLayoutX(110);
        label.setLayoutY(30);
        label.setText(minutes);
        return label;
    }

    /**
     * Method for creating the kilometer label on the route card
     * 
     * @param km Kilometers as a double
     * @return Formated label node
     */
    private Label createKMLabel(double km) {
        km = km * 100;
        km = Math.round(km);
        km = km / 100;
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger", 18.0));
        label.setLayoutX(230);
        label.setLayoutY(20);
        label.setText(km + " km");
        return label;
    }

    /**
     * Method for creating the dot with the assigned color for the route
     * 
     * @param color Color code of the desired color
     * @return Formated circle node
     */
    private Pane createCircle(String color) {
        Pane circle = new Pane();
        circle.setPrefHeight(20);
        circle.setPrefWidth(20);
        circle.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10;");

        circle.setLayoutX(20);
        circle.setLayoutY(20);

        return circle;
    }

    /**
     * Method for creating the bike icon on the card
     * 
     * @return Formatted group node with the svg paths
     */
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

    /**
     * Method for creating the walk icon on the card
     * 
     * @return Formatted group node with the svg paths
     */
    private Group createWalkIcon() {
        Group group = new Group();
        SVGPath head = new SVGPath();
        SVGPath body = new SVGPath();

        head.setContent(
                "m315.67 347.53c0 20.503-16.621 37.123-37.123 37.123-20.503 0-37.123-16.621-37.123-37.123 0-20.503 16.621-37.123 37.123-37.123 20.503 0 37.123 16.621 37.123 37.123z");
        body.setContent(
                "m516.35 490.41s-30.339 157.53-36.871 168.19c-5.5865 9.1154-49.18 80.642-49.18 80.642-9.3065 15.26-0.48739 26.17 9.3724 31.862 8.3938 4.8456 26.437 3.6458 32.403-6.5301 0 0 48.366-75.267 53.643-91.5 3.6534-11.238 12.143-57.857 12.143-57.857s46.996 48.47 52.143 57.143c6.4876 10.933 18.571 87.143 18.571 87.143 2.8898 13.56 15.822 17.982 29.286 15.714 10.633-1.7908 21.753-8.9851 19.286-22.143 0 0-10.746-88.36-19.286-102.86-10.191-17.302-65-76.429-65-76.429l15.714-70s10.086 20.446 17.143 29.286c8.0255 10.053 58.571 39.286 58.571 39.286 4.6363 3.1097 15.133 1.3962 19.286-6.4286 3.3332-6.2806 3.1763-16.454-4.2857-21.429 0 0-41.655-26.151-51.429-34.286-10.87-9.03-32.86-69.27-32.86-69.27-6.8208-9.3864-16.151-19.742-32.143-20-16.119-0.26028-24.187 8.6196-31.429 13.571 0 0-61.747 45.105-67.857 54.286-6.1469 9.236-17.143 78.571-17.143 78.571-1.7236 7.9 1.3621 14.253 10.714 16.429 11.443 2.662 19.645-4.4634 20.714-10 0 0 7.0508-54.765 12.143-62.857 5.9288-9.4214 26.346-20.521 26.346-20.521z");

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

    private Group createBusIcon() {
        Group group = new Group();
        SVGPath bus = new SVGPath();

        bus.setContent(
                "M367.524,92.122c-4.208-21.045-17.678-29.463-37.882-37.882c-19.918-8.299-67.648-18.229-102.872-18.507    C191.548,36.012,143.819,45.941,123.9,54.24c-20.204,8.418-33.673,16.836-37.882,37.882L70.866,208.794V369.56h26.096v25.211    c0,30.739,44.984,30.739,44.984,0V369.56h83.048h0.263h86.341v25.211c0,30.739,44.983,30.739,44.983,0V369.56h26.096V208.794    L367.524,92.122z M162.625,65.184h62.631h65.662c12.628,0,12.628,18.941,0,18.941h-65.815h-62.478    C149.997,84.125,149.997,65.184,162.625,65.184z M119.472,319.162c-11.918,0-21.58-9.662-21.58-21.58s9.662-21.579,21.58-21.579    s21.58,9.661,21.58,21.579S131.39,319.162,119.472,319.162z M225.256,221.09H110.797c-11.206,0-13.552-8.051-12.452-16.162    l11.793-84.621c1.62-10.281,5.105-17.059,18.444-17.059h96.521h99.857c13.34,0,16.824,6.778,18.443,17.059l11.795,84.621    c1.1,8.111-1.246,16.162-12.452,16.162H225.256z M334.07,319.162c-11.918,0-21.579-9.662-21.579-21.58    s9.661-21.579,21.579-21.579s21.579,9.661,21.579,21.579S345.988,319.162,334.07,319.162z");

        bus.setScaleX(0.1);
        bus.setScaleY(0.1);

        bus.setLayoutX(-152);
        bus.setLayoutY(-198);

        group.getChildren().add(bus);

        return group;
    }

    private Label createRouteTypeLabel(String text) {
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger", 11.0));
        label.setLayoutX(268);
        label.setLayoutY(6);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setText(text);
        return label;
    }

    private Label createPostCodeLabel(String text) {
        Label label = new Label();
        label.setTextFill(Color.BLACK);
        label.setFont(new Font("Frutiger", 11.0));
        label.setLayoutX(8);
        label.setLayoutY(51);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setText(text);
        return label;
    }

    public Route getRoute() {
        return route;
    }

    public RouteCardInfo getInfo() {
        return info;
    }

    public boolean showInfo(){

        if (!showinfo){
            showinfo = true;
            Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(this.prefHeightProperty(), 70),
                    new KeyValue(info.opacityProperty(), 0)
                ),
                new KeyFrame(Duration.seconds(0.05),
                    new KeyValue(this.prefHeightProperty(), (105 + (route.size() * 45))),
                    new KeyValue(info.opacityProperty(), 1)
                )
            );
            
            info.setVisible(true);
            timeline.play();
        } else {
            showinfo = false;
            Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(this.prefHeightProperty(), (105 + (route.size() * 45))),
                    new KeyValue(info.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.seconds(0.05),
                    new KeyValue(this.prefHeightProperty(), 70),
                    new KeyValue(info.opacityProperty(), 0)
                )
            );
            timeline.setOnFinished(event -> {
                info.setVisible(false);
            });
            timeline.play();
        }

        return showinfo;
    
    }
}
