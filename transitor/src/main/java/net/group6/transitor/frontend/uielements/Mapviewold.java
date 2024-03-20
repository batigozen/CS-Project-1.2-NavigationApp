package net.group6.transitor.frontend.uielements;

import java.io.InputStream;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Mapviewold extends Group {
    private ImageView mapView;
    private double width;
    private double height;
    private final int MIN_PIXELS = 500;
    private int imgId;

    public Mapviewold(String path){
        super();
        mapView = new ImageView();
        setMap(path);
        this.getChildren().add(mapView);
    }

    private void setMap(String path){
        InputStream file = getClass().getResourceAsStream(path);
        Image map = new Image(file);
        imgId = 0;

        mapView.setImage(map);
        mapView.setPreserveRatio(true);
        mapView.setFitWidth(1360);
        setEvents(map);    
    }

    private void setEvents(Image map){
        this.width = map.getWidth();
        this.height = map.getHeight();

        reset(mapView, width/1.4, height/1.4);
        ObjectProperty<Point2D> mouseDown = new SimpleObjectProperty<>();

        this.setOnMousePressed(e -> {
            
            Point2D mousePress = mapViewToImage(mapView, new Point2D(e.getX(), e.getY()));
            mouseDown.set(mousePress);
        });

        this.setOnMouseDragged(e -> {
            Point2D dragPoint = mapViewToImage(mapView, new Point2D(e.getX(), e.getY()));
            shift(mapView, dragPoint.subtract(mouseDown.get()));
            mouseDown.set(mapViewToImage(mapView, new Point2D(e.getX(), e.getY())));
        });

        mapView.setOnScroll(e -> {
            double delta = e.getDeltaY();
            Rectangle2D viewport = mapView.getViewport();

            double scale = outOfBoundsCheck(Math.pow(1.01, delta),

                // don't scale so we're zoomed in to fewer than MIN_PIXELS in any direction:
                Math.min(MIN_PIXELS / viewport.getWidth(), MIN_PIXELS / viewport.getHeight()),

                // don't scale so that we're bigger than image dimensions:
                Math.max(width / viewport.getWidth(), height / viewport.getHeight())

            );

            Point2D mouse = mapViewToImage(mapView, new Point2D(e.getX(), e.getY()));

            double newWidth = viewport.getWidth() * scale;
            double newHeight = viewport.getHeight() * scale;

            double newMinX = outOfBoundsCheck(mouse.getX() - (mouse.getX() - viewport.getMinX()) * scale, 
                    0, width - newWidth);
            double newMinY = outOfBoundsCheck(mouse.getY() - (mouse.getY() - viewport.getMinY()) * scale, 
                    0, height - newHeight);

            mapView.setViewport(new Rectangle2D(newMinX, newMinY, newWidth, newHeight));
        });

            mapView.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2) {
                reset(mapView, width, height);
            }
        });
    }

    private void reset(ImageView mapView, double width, double height) {
        mapView.setViewport(new Rectangle2D(0, 0, width, height));
    }

    private void shift(ImageView mapView, Point2D delta) {
        Rectangle2D viewport = mapView.getViewport();

        double width = mapView.getImage().getWidth() ;
        double height = mapView.getImage().getHeight() ;

        double maxX = width - viewport.getWidth();
        double maxY = height - viewport.getHeight();
        
        double minX = outOfBoundsCheck(viewport.getMinX() - delta.getX(), 0, maxX);
        double minY = outOfBoundsCheck(viewport.getMinY() - delta.getY(), 0, maxY);

        // for (Node node : this.getChildren()) {
        //     node.setLayoutX(node.getLayoutX()+delta.getX());
        //     node.setLayoutY(node.getLayoutY()+delta.getY());
        // }

        mapView.setViewport(new Rectangle2D(minX, minY, viewport.getWidth(), viewport.getHeight()));
    }

    private double outOfBoundsCheck(double value, double min, double max) {

        if (value < min)
            return min;
        if (value > max)
            return max;
        return value;
    }

    // convert mouse coordinates in the mapView to coordinates in the actual image:
    private Point2D mapViewToImage(ImageView mapView, Point2D mapViewCoordinates) {
        double xProportion = mapViewCoordinates.getX() / mapView.getBoundsInLocal().getWidth();
        double yProportion = mapViewCoordinates.getY() / mapView.getBoundsInLocal().getHeight();

        Rectangle2D viewport = mapView.getViewport();
        return new Point2D(
                viewport.getMinX() + xProportion * viewport.getWidth(), 
                viewport.getMinY() + yProportion * viewport.getHeight());
    }

    public double getWidth(){
        return width;
    }

    public double getHeight(){
        return height;
    }
}
