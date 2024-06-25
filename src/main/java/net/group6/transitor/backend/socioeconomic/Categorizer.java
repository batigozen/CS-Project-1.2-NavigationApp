package net.group6.transitor.backend.socioeconomic;

import java.util.Arrays;
import java.util.List;

import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.models.socioeconomic.Feature;

/**
 * Categorizes places into different value categories based on their type.
 * Also assigns weights to each category.
 */
public class Categorizer {
    private static final List<String> veryHighValuePlaces = Arrays.asList("hospital", "university", "theatre",
            "restaurant", "mall", "department_store", "boutique", "museum", "attraction", "theme_park");
    private static final List<String> highValuePlaces = Arrays.asList("university", "theatre", "restaurant",
            "supermarket", "bookstore", "clothing", "viewpoint", "zoo", "park");
    private static final List<String> mediumValuePlaces = Arrays.asList("school", "clinic", "library", "cafe",
            "viewpoint", "zoo", "park");
    private static final List<String> lowValuePlaces = Arrays.asList("convenience", "kiosk", "gift_shop", "information",
            "artwork");
    private static final List<String> veryLowValuePlaces = Arrays.asList("park", "bus_stop", "bench");

    private static final List<String> shoppingTrips = Arrays.asList(
            "tobacco",
            "variety_store",
            "watches",
            "erotic",
            "cannabis",
            "drugs_paraphernalia",
            "paint",
            "beverages",
            "hifi",
            "second_hand",
            "storage_rental",
            "ticket",
            "wholesale",
            "tea",
            "kiosk",
            "car_parts",
            "pawnbroker",
            "baby_goods",
            "market",
            "craft",
            "carpet",
            "bed",
            "mall",
            "massage",
            "hairdresser_supply",
            "fabric",
            "marketplace",
            "fuel",
            "atm",
            "car_wash",
            "car_rental");
    private static final List<String> recreationalTrips = Arrays.asList(
            "museum",
            "viewpoint",
            "information",
            "artwork",
            "hotel",
            "attraction",
            "zoo",
            "hostel",
            "guest_house",
            "apartment",
            "caravan_site",
            "gallery",
            "fountain", "cinema", "theatre", "arts_centre", "nightclub",
            "drinking_water", "casino", "hunting_stand", "binoculars",
            "public_bookcase","library", "resthouse", "photo_booth", "bench", "brothel", "shower") ;
    private static final List<String> restaurantTrips = Arrays.asList(
            "restaurant", "fast_food", "cafe", "bar", "pub", "ice_cream", "food_court", "vending_machine", "water_point");

    private static final List<String> workTrips = Arrays.asList(
            "recycling", "post_box", "police", "courthouse", "university",
            "parking_entrance", "parking", "bank", "post_office",
            "information", "school", "pharmacy", "clinic", "fire_station",
            "veterinary", "childcare", "dentist", "nursing_home", "doctors",
            "prep_school", "community_centre", "college", "social_facility",
            "townhall", "bureau_de_change", "charging_station", "hospital",
            "bicycle_rental", "sanitary_dump_station", "toilets",
            "luggage_locker", "parking_space", "shelter", "waste_basket", "clock");

    // Order: Work Trip, Shopping Trip, Restaurant Trip, Recreational Trip
    
    private static final List<Double>walkBetas = Arrays.asList(1.683, 2.106, 1.397, 0.769);
    private static final List<Double>bikeBetas = Arrays.asList(0.203, 0.514, 0.122, 0.375);
    private static final List<Double>transitBetas = Arrays.asList(0.143, 0.092, 2.150, 2.150);

    private static final double veryHighValueWeight = 1;
    private static final double highValueWeight = 0.8;
    private static final double mediumValueWeight = 0.6;
    private static final double lowValueWeight = 0.4;
    private static final double veryLowValueWeight = 0.2;


    /**
     * Assigns weights to each feature based on its value category.
     * 
     * @param features List of features to categorize
     * @return List of features with weights assigned
     */
    public static List<Feature> addWeights(List<Feature> features) {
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

    /**
     * Get the beta value for a given type and transport type.
     * 
     * @param type Type of the feature
     * @param transportType Type of transport
     * @return Beta value
     */
    public static double getBeta(String type, TransportType transportType) {
        int index = 0;
        if (workTrips.contains(type)) {
            index = 0;
        } else if (shoppingTrips.contains(type)) {
            index = 1;
        } else if (restaurantTrips.contains(type)) {
            index = 2;
        } else if (recreationalTrips.contains(type)) {
            index = 3;
        }
        switch (transportType) {
            case WALK:
                return walkBetas.get(index);
            case BIKE:
                return bikeBetas.get(index);
            case BUS:
                return transitBetas.get(index);
            default:
                return 0;
        }
    }
}
