import java.util.HashMap;
import java.util.Map;

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.backend.models.PostalCodeMap;
import net.group6.transitor.frontend.uielements.MapView;

public class PointValues {

    private static HashMap<PostalCodeMap, Pair<Integer, Integer>> pointMap = new HashMap<>();


    public PointValues(PostalCodeMap map){

        double minLat = Double.valueOf(data[0][1]);
        double minLong = Double.valueOf(data[0][2]);

        double maxLat = Double.valueOf(data[data.length - 1][1]);
        double maxLong = Double.valueOf(data[data.length - 1][2]);

        double pictureWidth = MapView.WIDTH;
        double pictureHeight = MapView.HEIGHT;
        
        //these calculate how much each pixel represents in terms of latitude and longitude
        double perPixelWidth = (maxLat - minLat) / pictureWidth;
        double perPixelHeight = (maxLong - minLong) / pictureHeight;
        
        postalCodeMap.values().forEach(postalCode -> {
            int approximateX = Math.ceil(postalCode.getCoordinate().getLatitude() - minLat) / perPixelWidth;
            int approximateY = Math.ceil(postalCode.getCoordinate().getLongitude() - minLong) / perPixelHeight;

            pointMap.put(postalCode, new Pair<approximateX, approximateY>());
        });

    }

    public static Pair<Integer, Integer> getXY(PostCode postalCode) {
        return pointMap.get(postalCode);
    }

}
