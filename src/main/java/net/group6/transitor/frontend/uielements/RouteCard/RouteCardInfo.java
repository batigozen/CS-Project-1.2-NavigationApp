package net.group6.transitor.frontend.uielements.RouteCard;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import net.group6.transitor.backend.models.bus.BusRoute;
import net.group6.transitor.backend.models.routing.BusPath;
import net.group6.transitor.backend.models.routing.Path;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.routing.DistanceCalculator;

public class RouteCardInfo extends Pane{
    public RouteCardInfo(Route route){
        super();

        setCardStyle(route.size());
        
        int index = 0;
         for (Path path : route) {

            if(path.equals(route.getFirst())){
                Label startLabel = createStopLabel(path.getFrom());
                this.getChildren().addAll(startLabel);
            }

            Line line = createLine(path);
            line.setTranslateY(index);

            
            Group transportLabel = createTransportLabel(path);
            Label minLabel = createMinutesLabel(path);

            
            transportLabel.setTranslateY(index);
            minLabel.setTranslateY(index);

            if (path.getTransportType().equals(TransportType.WALK)){
                Node walkIcon = createWalkIcon();
                walkIcon.setTranslateY(index);
                this.getChildren().add(walkIcon);
            } else if (path.getTransportType().equals(TransportType.BIKE)){
                Node bikeIcon = createBikeIcon();
                bikeIcon.setTranslateY(index);
                this.getChildren().add(bikeIcon);
            } else if (path.getTransportType().equals(TransportType.BUS)){
                Node busIcon = createBusIcon();
                busIcon.setTranslateY(index);
                this.getChildren().add(busIcon);
            }
        
            index+=45;

            Label stopLabel = createStopLabel(path.getTo());
            stopLabel.setTranslateY(index);

            this.getChildren().addAll(line,stopLabel,transportLabel,minLabel);
         }

         index = 0;
         for (Path path : route) {
            if(path.equals(route.getFirst())){
                Circle startDot = createDot();

                this.getChildren().addAll(startDot);
            }
            index += 45;

            Circle dot = createDot();
            dot.setTranslateY(index);
            this.getChildren().add(dot);
         }
    }

    private void setCardStyle(int size) {
        this.setStyle(
                "-fx-background-color: transparent; -fx-background-radius: 0 0 10px 10px; -fx-border-width: 1px 0 0 0; -fx-border-color: #d1d1d1; -fx-border-radius: 0 0 10px 10px;");
        this.setPrefWidth(310);
        this.setPrefHeight(35 + (size*45));
    }

    private Line createLine(Path path){
        Line line = new Line(-6, -21, -6, 24);
        line.setLayoutX(81);
        line.setLayoutY(36);

        line.setStrokeWidth(4);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        line.setStrokeType(StrokeType.CENTERED);
        line.setStrokeDashOffset(10);

        if (path.getTransportType().equals(TransportType.WALK)){
            line.setStroke(Color.web("#757575"));
            line.setStyle("-fx-stroke-dash-array: 5;");
        } else if (path.getTransportType().equals(TransportType.BIKE)){
            line.setStroke(Color.web("#757575"));
        } else if (path.getTransportType().equals(TransportType.BUS)){
            if (path instanceof BusPath){
                BusRoute busRoute = ((BusPath)path).getBusRoute();
                line.setStroke(Color.web("#" + busRoute.getRouteColor()));
            }
        }
        return line;
    }

    private Circle createDot(){
        Circle dot = new Circle(5);
        dot.setStroke(Color.BLACK);
        dot.setFill(Color.WHITE);
        dot.setStrokeWidth(2);

        dot.setLayoutX(75);
        dot.setLayoutY(15);
        
        return dot;
    }

    private Label createMinutesLabel(Path path){
        String minutes = DistanceCalculator.convertTimeSeconds(path.getDuration());
        Label minLabel = new Label(minutes);
        minLabel.setTextFill(Color.BLACK);
        minLabel.setFont(new Font("Frutiger", 13.0));
        minLabel.setLayoutX(6);
        minLabel.setLayoutY(30);
        minLabel.setPrefWidth(39);
        minLabel.setPrefHeight(15);
        minLabel.setAlignment(Pos.CENTER_RIGHT);

        return minLabel;
    }

    private Label createStopLabel(String text){
        Label stoplabel = new Label(text);
        stoplabel.setTextFill(Color.BLACK);
        stoplabel.setFont(new Font("Frutiger Bold", 14.0));
        stoplabel.setMaxWidth(220);
        stoplabel.setLayoutX(86);
        stoplabel.setLayoutY(7);

        return stoplabel;  
    }

    private Group createTransportLabel(Path path){
        Group group = new Group();

        Label transportLabel = new Label();
        transportLabel.setTextFill(Color.BLACK);
        transportLabel.setFont(new Font("Frutiger", 13.0));
        transportLabel.setWrapText(true);
        transportLabel.setLayoutX(86);
        transportLabel.setLayoutY(23);
        transportLabel.setPrefWidth(185);
        transportLabel.setPrefHeight(30);

        if (path.getTransportType().equals(TransportType.WALK)){
            transportLabel.setText("Walk");
        } else if (path.getTransportType().equals(TransportType.BIKE)){
            transportLabel.setText("Bike");
        } else if (path.getTransportType().equals(TransportType.BUS)){
            if(path instanceof BusPath){
                BusRoute busRoute = ((BusPath)path).getBusRoute();
                transportLabel.setText("Maastricht Boschpoort - Villapark"); //TODO add call for full bus line name
                Pane busLabel = createBusLabel(busRoute.getRouteShortName(), busRoute.getRouteTextColor(), busRoute.getRouteColor());
                busLabel.setLayoutX(86);
                busLabel.setLayoutY(29);
                transportLabel.setTranslateX(5 + calculateBusLabelSize(busRoute.getRouteShortName()));
                group.getChildren().add(busLabel);
            }
        }
        group.getChildren().add(transportLabel);

        return group;
    }

    private Pane createBusLabel(String lineName, String textColor, String lineColor){
        Pane labelPane = new Pane();
        Label label = new Label();
        
        int height = 15;
        int width = calculateBusLabelSize(lineName); 

        label.setText(lineName);
        label.setTextFill(Color.web("#" + textColor));
        label.setFont(new Font("Frutiger", 11.0));
        label.setPrefHeight(height);
        label.setPrefWidth(width);
        label.setAlignment(Pos.CENTER);

        labelPane.setStyle("-fx-background-radius: 5px; -fx-background-color: #" +  lineColor + ";");
        labelPane.setPrefHeight(height);
        labelPane.setPrefWidth(width);

        labelPane.getChildren().add(label);

        return labelPane;
    }

    private int calculateBusLabelSize(String text){
        return (text.length()*5) + 10; //5px per character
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

        head.setScaleX(0.05);
        head.setScaleY(0.05);
        body.setScaleX(0.05);
        body.setScaleY(0.05);
        wheel.setScaleX(0.05);
        wheel.setScaleY(0.05);
        wheel2.setScaleX(0.05);
        wheel2.setScaleY(0.05);

        head.setLayoutX(-256);
        head.setLayoutY(-65.5);
        body.setLayoutX(-211);
        body.setLayoutY(-204);
        wheel.setLayoutX(-335);
        wheel.setLayoutY(-314);
        wheel2.setLayoutX(-322);
        wheel2.setLayoutY(-314);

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

        head.setContent(
                "m315.67 347.53c0 20.503-16.621 37.123-37.123 37.123-20.503 0-37.123-16.621-37.123-37.123 0-20.503 16.621-37.123 37.123-37.123 20.503 0 37.123 16.621 37.123 37.123z");
        body.setContent(
                "m516.35 490.41s-30.339 157.53-36.871 168.19c-5.5865 9.1154-49.18 80.642-49.18 80.642-9.3065 15.26-0.48739 26.17 9.3724 31.862 8.3938 4.8456 26.437 3.6458 32.403-6.5301 0 0 48.366-75.267 53.643-91.5 3.6534-11.238 12.143-57.857 12.143-57.857s46.996 48.47 52.143 57.143c6.4876 10.933 18.571 87.143 18.571 87.143 2.8898 13.56 15.822 17.982 29.286 15.714 10.633-1.7908 21.753-8.9851 19.286-22.143 0 0-10.746-88.36-19.286-102.86-10.191-17.302-65-76.429-65-76.429l15.714-70s10.086 20.446 17.143 29.286c8.0255 10.053 58.571 39.286 58.571 39.286 4.6363 3.1097 15.133 1.3962 19.286-6.4286 3.3332-6.2806 3.1763-16.454-4.2857-21.429 0 0-41.655-26.151-51.429-34.286-10.87-9.03-32.86-69.27-32.86-69.27-6.8208-9.3864-16.151-19.742-32.143-20-16.119-0.26028-24.187 8.6196-31.429 13.571 0 0-61.747 45.105-67.857 54.286-6.1469 9.236-17.143 78.571-17.143 78.571-1.7236 7.9 1.3621 14.253 10.714 16.429 11.443 2.662 19.645-4.4634 20.714-10 0 0 7.0508-54.765 12.143-62.857 5.9288-9.4214 26.346-20.521 26.346-20.521z");

        head.setScaleX(0.042);
        head.setScaleY(0.042);
        body.setScaleX(0.042);
        body.setScaleY(0.042);

        head.setLayoutX(-220);
        head.setLayoutY(-317.5);
        body.setLayoutX(-499);
        body.setLayoutY(-559);

        group.getChildren().add(head);
        group.getChildren().add(body);

        return group;
    }

    private Group createBusIcon() {
        Group group = new Group();
        SVGPath bus = new SVGPath();

        bus.setContent(
                "M367.524,92.122c-4.208-21.045-17.678-29.463-37.882-37.882c-19.918-8.299-67.648-18.229-102.872-18.507    C191.548,36.012,143.819,45.941,123.9,54.24c-20.204,8.418-33.673,16.836-37.882,37.882L70.866,208.794V369.56h26.096v25.211    c0,30.739,44.984,30.739,44.984,0V369.56h83.048h0.263h86.341v25.211c0,30.739,44.983,30.739,44.983,0V369.56h26.096V208.794    L367.524,92.122z M162.625,65.184h62.631h65.662c12.628,0,12.628,18.941,0,18.941h-65.815h-62.478    C149.997,84.125,149.997,65.184,162.625,65.184z M119.472,319.162c-11.918,0-21.58-9.662-21.58-21.58s9.662-21.579,21.58-21.579    s21.58,9.661,21.58,21.579S131.39,319.162,119.472,319.162z M225.256,221.09H110.797c-11.206,0-13.552-8.051-12.452-16.162    l11.793-84.621c1.62-10.281,5.105-17.059,18.444-17.059h96.521h99.857c13.34,0,16.824,6.778,18.443,17.059l11.795,84.621    c1.1,8.111-1.246,16.162-12.452,16.162H225.256z M334.07,319.162c-11.918,0-21.579-9.662-21.579-21.58    s9.661-21.579,21.579-21.579s21.579,9.661,21.579,21.579S345.988,319.162,334.07,319.162z");

        bus.setScaleX(0.05);
        bus.setScaleY(0.05);

        bus.setLayoutX(-170 );
        bus.setLayoutY(-190);

        group.getChildren().add(bus);

        return group;
    }
}
