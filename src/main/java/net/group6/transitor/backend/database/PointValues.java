package net.group6.transitor.backend.database;

import java.util.HashMap;
import java.util.List;

import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.frontend.uielements.MapView;

public class PointValues {

    private static HashMap<PostCode, Point> pointMap = new HashMap<>();

    /*
     * Usage: 
     * PointValues#getPoint(PostCode)#getX
     * PointValues#getPoint(PostCode)#getY
     * 
     */


    public PointValues(List<PostCode> codes){

        double minLong = codes.get(0).getCoordinate().getLongitude();
        double minLat = codes.get(0).getCoordinate().getLatitude();

        double maxLong = codes.get(codes.size() - 1).getCoordinate().getLongitude();
        double maxLat = codes.get(codes.size() - 1).getCoordinate().getLatitude();

        double pictureWidth = MapView.width;
        double pictureHeight = MapView.height;
        
        //these calculate how much each pixel represents in terms of latitude and longitude
        double perPixelWidth = (maxLat - minLat) / pictureWidth;
        double perPixelHeight = (maxLong - minLong) / pictureHeight;
        
        codes.forEach(postalCode -> {
            int approximateX = (int) (Math.ceil(postalCode.getCoordinate().getLongitude() - minLat) / perPixelWidth);
            int approximateY = (int) (Math.ceil(postalCode.getCoordinate().getLatitude() - minLong) / perPixelHeight);

            pointMap.put(postalCode, Point.of(approximateX, approximateY));
        });
    }

    public static Point getPoint(PostCode postalCode) {
        return pointMap.get(postalCode);
    }

}

class Point {

    private final int x, y;

    public Point(int x, int y){
        this.x = x;
        this.y = y;
    }

    public int getX(){
        return x;
    }

    public int getY(){
        return y;
    }

    public static Point of(int x, int y){
        return new Point(x, y);
    }
}
