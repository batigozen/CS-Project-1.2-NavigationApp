package net.group6.transitor.frontend.uielements;

import java.io.InputStream;

import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class MapView extends Group {
    private ImageView mapView;
    private double width = 1360;
    private double height = 800;
    private double scaledWidth;
    private double scaledHeight;

    private static final double MIN_SCALE = 1;
    private static final double MAX_SCALE = 10;


    private double originalMouseX;
    private double originalMouseY;
    private double originalTranslateX;
    private double originalTranslateY;

    public MapView(String path){
        super();
        mapView = new ImageView();
        setMap(path);
        this.getChildren().add(mapView);
    }

    private void setMap(String path){
        InputStream file = getClass().getResourceAsStream(path);
        Image map = new Image(file);
        

        mapView.setImage(map);
        mapView.setPreserveRatio(true);
        mapView.setFitWidth(1360);

        this.setScaleX(1.5);
        this.setScaleY(1.5);


        setEvents(map);
    }

    private void setEvents(Image map){

        this.setOnMousePressed(event -> {
            originalMouseX = event.getSceneX();
            originalMouseY = event.getSceneY();
            originalTranslateX = this.getTranslateX();
            originalTranslateY = this.getTranslateY();
        });

        this.setOnMouseDragged(event -> {
            double offsetX = event.getSceneX() - originalMouseX;
            double offsetY = event.getSceneY() - originalMouseY;
            double newTranslateX = originalTranslateX + offsetX;
            double newTranslateY = originalTranslateY + offsetY;

            double aspectRatio = map.getWidth() / map.getHeight();
            double realWidth = mapView.getFitWidth();
            double realHeight = mapView.getFitWidth() / aspectRatio;
            double deltaHeight = (realHeight - height)/2;

            // Ensure the image cannot move out of the frame
            scaledWidth = realWidth*this.getScaleX();
            scaledHeight = realHeight*this.getScaleY();

            double minX = ((scaledWidth - width)/2)-newTranslateX;
            double maxX = ((scaledWidth - width)/2)+newTranslateX;
            double minY = ((scaledHeight - height)/2)-deltaHeight-newTranslateY;
            double maxY = ((scaledHeight - height)/2)+deltaHeight+newTranslateY;

            if (minX < 0) {
                newTranslateX = this.getTranslateX();
            } else if (maxX < 0){
                newTranslateX = this.getTranslateX();
            }

            if (minY < 0) {
                newTranslateY = this.getTranslateY();
            } else if (maxY < 0){
                newTranslateY = this.getTranslateY();
            }

            this.setTranslateX(newTranslateX);
            this.setTranslateY(newTranslateY);
        });

        this.setOnScroll(event -> {
            double deltaY = event.getDeltaY();
            double scaleFactor = this.getScaleX() + deltaY / 100;

            // Ensure the scale stays within the defined range
            scaleFactor = Math.min(Math.max(scaleFactor, MIN_SCALE), MAX_SCALE);

            this.setScaleX(scaleFactor);
            this.setScaleY(scaleFactor);

            double aspectRatio = map.getWidth() / map.getHeight();
            double realWidth = mapView.getFitWidth();
            double realHeight = mapView.getFitWidth() / aspectRatio;
            double deltaHeight = realHeight - height;

            scaledWidth = realWidth*this.getScaleX();
            scaledHeight = realHeight*this.getScaleY();

            double minX = ((scaledWidth - width)/2)-mapView.getTranslateX();
            double maxX = ((scaledWidth - width)/2)+mapView.getTranslateX();
            double minY = ((scaledHeight - height)/2)-deltaHeight-mapView.getTranslateY();
            double maxY = ((scaledHeight - height)/2)+deltaHeight+mapView.getTranslateY();

            System.out.println(minX);

            // if (minX < 0) {
            //     this.setTranslateX(originalTranslateX+minX);
            // } else if (maxX < 0){
            //     this.setTranslateX(originalTranslateX-maxX);
            // }

            // if (minY < 0) {
            //     this.setTranslateY(originalTranslateY-minY);
            // } else if (maxY < 0){
            //     this.setTranslateY(originalTranslateY+maxY);
            // }


            // Adjust mouse movement delta to the zoom ratio
            double adjustmentFactor = scaleFactor / (scaleFactor - deltaY / 100);
            originalMouseX = event.getSceneX() - (event.getSceneX() - originalMouseX) * adjustmentFactor;
            originalMouseY = event.getSceneY() - (event.getSceneY() - originalMouseY) * adjustmentFactor;

            event.consume();
        });
    }
}
