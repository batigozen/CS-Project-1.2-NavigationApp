package net.group6.transitor.backend.socioeconomic;

import java.util.Arrays;
import java.util.List;

import net.group6.transitor.backend.models.socioeconomic.Feature;

public class Categorizer {
    private static final List<String> veryHighValuePlaces = Arrays.asList(
  "hospital", "university", "theatre", "restaurant", "mall", "department_store", "boutique", "museum", "attraction", "theme_park");
  private static final List<String> highValuePlaces = Arrays.asList(
  "university", "theatre", "restaurant", "supermarket", "bookstore", "clothing", "viewpoint", "zoo", "park"
);
private static final List<String> mediumValuePlaces = Arrays.asList(
  "school", "clinic", "library", "cafe", "viewpoint", "zoo", "park"
);
private static final List<String> lowValuePlaces = Arrays.asList(
  "convenience", "kiosk", "gift_shop", "information", "artwork"
);
private static final List<String> veryLowValuePlaces = Arrays.asList(
  "park", "bus_stop", "bench"
);

private static final double veryHighValueWeight = 1;
private static final double highValueWeight = 0.8;
private static final double mediumValueWeight = 0.6;
private static final double lowValueWeight = 0.4;
private static final double veryLowValueWeight = 0.2;


    public static List<Feature> addWeights(List<Feature> features){
        for (Feature feature : features) {
            if (veryHighValuePlaces.contains(feature.getName())) {
                feature.setWeight(veryHighValueWeight);
            } else if (highValuePlaces.contains(feature.getName())) {
                feature.setWeight(highValueWeight);
            } else if (mediumValuePlaces.contains(feature.getName())) {
                feature.setWeight(mediumValueWeight);
            } else if (lowValuePlaces.contains(feature.getName())) {
                feature.setWeight(lowValueWeight);
            } else if (veryLowValuePlaces.contains(feature.getName())) {
                feature.setWeight(veryLowValueWeight);
            }
        }
        return features;
    }
}
