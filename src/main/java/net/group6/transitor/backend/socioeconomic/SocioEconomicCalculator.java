package net.group6.transitor.backend.socioeconomic;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.errors.NoRouteFoundException;
import net.group6.transitor.backend.logic.Router;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Route;
import net.group6.transitor.backend.models.routing.RouteConfig;
import net.group6.transitor.backend.models.routing.RouteConfig.DistanceType;
import net.group6.transitor.backend.models.routing.RouteConfig.RouteType;
import net.group6.transitor.backend.models.routing.RouteConfig.TransportType;
import net.group6.transitor.backend.models.socioeconomic.Feature;
import net.group6.transitor.backend.routing.bus_connections.BusNetworkManager;

/**
 * This class calculates the accessibility of a post code based on the features and the distance to the post code.
 * The accessibility is calculated using the impedance formula: e^(-beta*distance)
 * The beta value is calculated based on the feature and the transportation type.
 */
public class SocioEconomicCalculator {
    private DataFacade database;
    private BusNetworkManager busNetworkManager;
    //private double beta = 1.397;

    public SocioEconomicCalculator(DataFacade database, BusNetworkManager busNetworkManager) {
        this.database = database;
        this.busNetworkManager = busNetworkManager;
    }

    public double getAccessibility(PostCode postCode, List<Feature> features) throws NoRouteFoundException, IOException, SQLException {
        double accessibility = 0;

        for (Feature feature : features) {
            try {
                BestDuration duration = getBestDuration(postCode,feature.getPostCode());
                accessibility += feature.getWeight()*calculateImpedance(duration, feature);
            } catch (Exception e) {
                e.printStackTrace();
                continue;
            }
            
        }

        return accessibility;
    }

    private double calculateImpedance(BestDuration distance, Feature feature) {
        double beta = Categorizer.getBeta(feature.getName(), distance.getTransportType());
        return Math.pow(Math.E, -(beta*distance.getDistance()));
    }

    private BestDuration getBestDuration(PostCode postCode, PostCode destination) throws NoRouteFoundException, IOException, SQLException {
        BestDuration bestDuration;
        double walkDuration = calculateDurartion(postCode, destination, TransportType.WALK);
        // double bikeDuration = calculateDurartion(postCode, destination, TransportType.BIKE);
        // double busDuration = calculateDurartion(postCode, destination, TransportType.BUS);

        // if (walkDuration < bikeDuration && walkDuration < busDuration) {
        //     bestDuration = new BestDuration(walkDuration, TransportType.WALK);
        // } else if (bikeDuration < walkDuration && bikeDuration < busDuration) {
        //     bestDuration = new BestDuration(bikeDuration, TransportType.BIKE);
        // } else {
        //     bestDuration = new BestDuration(busDuration, TransportType.BUS);
        // }

        bestDuration = new BestDuration(walkDuration, TransportType.WALK);
        return bestDuration;
    }

    private double calculateDurartion(PostCode postCode, PostCode destination, TransportType selectedTransportationType) throws NoRouteFoundException, IOException, SQLException {
        LocalTime startTime = LocalTime.now(); // Replace with a number of times for a better result

        RouteConfig routeConfig = new RouteConfig(postCode, destination, selectedTransportationType, DistanceType.AERIAL, // Change to ACTUAL for better result
                        RouteType.INDIRECT, startTime);

                // Calculate Route
                Router router = new Router(database);
                Route route = router.computeRoute(routeConfig, busNetworkManager);
        
        return route.getDistance();
    }

    class BestDuration {
        private double distance;
        private TransportType transportType;

        public BestDuration(double distance, TransportType transportType) {
            this.distance = distance;
            this.transportType = transportType;
        }

        public double getDistance() {
            return distance;
        }

        public TransportType getTransportType() {
            return transportType;
        }
    }
}
