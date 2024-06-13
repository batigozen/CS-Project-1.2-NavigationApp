package net.group6.transitor.frontend.uielements;

import java.io.InputStream;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.frontend.handlers.CoordinateTranslator;
import net.group6.transitor.frontend.uielements.RouteLine.RouteLine;

/**
 * Display a map view
 * 
 * @attribute mapView The image view to display the map
 * @attribute map The image of the map
 * @attribute width The width of the screen
 * @attribute height The height of the screen
 * @attribute scaledWidth The scaled width of the map
 * @attribute scaledHeight The scaled height of the map
 * @attribute realWidth The real width of the map (in the image view)
 * @attribute realHeight The real height of the map (in the image view)
 * @attribute deltaHeight The amount of height that is not displayed
 * @attribute MIN_SCALE The minimum scale of the map
 * @attribute MAX_SCALE The maximum scale of the map
 * @attribute originalMouseX The original mouse x position
 * @attribute originalMouseY The original mouse y position
 * @attribute originalTranslateX The original translate x position
 * @attribute originalTranslateY The original translate y position
 * 
 * @see Group
 */
public class MapView extends Group {
    private ImageView mapView;
    private Image map;
    private CoordinateTranslator translator;
    public static double width = 1360;
    public static double height = 800;
    private double scaledWidth;
    private double scaledHeight;

    private double realWidth;
    private double realHeight;
    private double deltaHeight;

    private static final double MIN_SCALE = 1;
    private static final double MAX_SCALE = 10;


    private double originalMouseX;
    private double originalMouseY;
    private double originalTranslateX;
    private double originalTranslateY;

    /**
     * Create a new MapView instance
     * 
     * @param path The path to the map image
     */
    public MapView(String path){
        super();
        mapView = new ImageView();
        setMap(path);
        this.getChildren().add(mapView);
        translator = new CoordinateTranslator(this);
    }

    /**
     * Set the map image
     * 
     * @param path The path to the map image
     */
    private void setMap(String path){
        InputStream file = getClass().getResourceAsStream(path);
        map = new Image(file);

        mapView.setImage(map);
        mapView.setPreserveRatio(true);
        mapView.setFitWidth(1360);

        this.setScaleX(1.5);
        this.setScaleY(1.5);

        calculateConstants();
        setEvents(map);
    }

    /**
     * Set the events for the map (like scrool to zoom and drag to move)
     * 
     * @param map The map image
     */
    private void setEvents(Image map){

        // Store the original mouse position and translation
        this.setOnMousePressed(event -> {
            originalMouseX = event.getSceneX();
            originalMouseY = event.getSceneY();
            originalTranslateX = this.getTranslateX();
            originalTranslateY = this.getTranslateY();
        });

        // Drag to move
        this.setOnMouseDragged(event -> {
            double offsetX = event.getSceneX() - originalMouseX;
            double offsetY = event.getSceneY() - originalMouseY;
            double newTranslateX = originalTranslateX + offsetX;
            double newTranslateY = originalTranslateY + offsetY;

            // Ensure the map cannot move out of the frame
            calculateScaled();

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

        // Zoom in and out
        this.setOnScroll(event -> {
            double deltaY = event.getDeltaY();
            double scaleFactor = this.getScaleX() + deltaY / 100;

            // Ensure the scale stays within the defined range
            scaleFactor = Math.min(Math.max(scaleFactor, MIN_SCALE), MAX_SCALE);

            this.setScaleX(scaleFactor);
            this.setScaleY(scaleFactor);

            for (Node node : this.getChildren()) {
                if (node instanceof RouteLine){
                    ((RouteLine)node).setLineScale(((MAX_SCALE+(2*MIN_SCALE))-scaleFactor)/MAX_SCALE);
                    ((RouteLine)node).setDotScale(((MAX_SCALE+(2*MIN_SCALE))-scaleFactor)/MAX_SCALE);
                }
            }


            // Ensure the map cannot move out of the frame
            calculateScaled();
            
            double minX = ((scaledWidth - width)/2)-this.getTranslateX();
            double maxX = ((scaledWidth - width)/2)+this.getTranslateX();
            double minY = ((scaledHeight - height)/2)-deltaHeight-this.getTranslateY();
            double maxY = ((scaledHeight - height)/2)+deltaHeight+this.getTranslateY();

            if (minX < 0) {
                this.setTranslateX(this.getTranslateX()+minX);
            } else if (maxX < 0){
                this.setTranslateX(this.getTranslateX()-maxX);
            }

            if (minY < 0) {
                this.setTranslateY(this.getTranslateY()+minY);
            } else if (maxY < 0){
                this.setTranslateY(this.getTranslateY()-maxY);
            }


            // Adjust mouse movement delta to the zoom ratio
            double adjustmentFactor = scaleFactor / (scaleFactor - deltaY / 100);
            originalMouseX = event.getSceneX() - (event.getSceneX() - originalMouseX) * adjustmentFactor;
            originalMouseY = event.getSceneY() - (event.getSceneY() - originalMouseY) * adjustmentFactor;

            event.consume();
        });
    }
    /**
     * Calculate the constants for the map
     */
    private void calculateConstants(){
        double aspectRatio = map.getWidth() / map.getHeight();
        realWidth = mapView.getFitWidth();
        realHeight = mapView.getFitWidth() / aspectRatio;
        deltaHeight = (realHeight - height)/2;
    }
    /**
     * Calculate the scaled width and height of the map
     */
    private void calculateScaled(){
        scaledWidth = realWidth*this.getScaleX();
        scaledHeight = realHeight*this.getScaleY();
    }

    /**
     * Get the real width of the map
     * 
     * @return The real width of the map
     */
    public double getRealWidth(){
        return realWidth;
    }

    /**
     * Get the real height of the map
     * 
     * @return The real height of the map
     */
    public double getRealHeight(){
        return realHeight;
    }


    public void zoomInToCoordinate(Coordinate coordinate, double targetScale) {
    // Ensure the scale stays within the defined range
    targetScale = Math.min(Math.max(targetScale, MIN_SCALE), MAX_SCALE);

    // Convert the coordinate to pixel values
    double pixelX = translator.getXPosition(coordinate);
    double pixelY = translator.getYPosition(coordinate);

    // Calculate the scaling factor
    double scaleFactor = targetScale / this.getScaleX();

    // Calculate the new translation to center the coordinate
    double newCenterX = pixelX * scaleFactor;
    double newCenterY = pixelY * scaleFactor;
    
    // Get the current center of the view
    double currentCenterX = width / 2 - this.getTranslateX();
    double currentCenterY = height / 2 - this.getTranslateY();

    // Calculate the translation needed to move the new center to the screen center
    double translateX = this.getTranslateX() + (currentCenterX - newCenterX);
    double translateY = this.getTranslateY() + (currentCenterY - newCenterY);

    // Apply the new scale
    this.setScaleX(targetScale);
    this.setScaleY(targetScale);

    // Calculate the scaled dimensions of the map
    calculateScaled();

    // Ensure the map does not move out of the frame
    double minX = width / 2 - scaledWidth / 2;
    double maxX = width / 2 + scaledWidth / 2 - width;
    double minY = height / 2 - scaledHeight / 2;
    double maxY = height / 2 + scaledHeight / 2 - height;

    // Adjust translation to stay within bounds
    translateX = Math.min(Math.max(translateX, minX), maxX);
    translateY = Math.min(Math.max(translateY, minY), maxY);

    // Apply the adjusted translation
    this.setTranslateX(translateX);
    this.setTranslateY(translateY);
}

    
    
    
}
