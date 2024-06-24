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

public class SocioEconomicCalculator {
    private DataFacade database;
    private BusNetworkManager busNetworkManager;
    private double beta = 0.5;

    public SocioEconomicCalculator(DataFacade database, BusNetworkManager busNetworkManager) {
        this.database = database;
        this.busNetworkManager = busNetworkManager;
    }

    public double getAccessibility(PostCode postCode, List<Feature> features) throws NoRouteFoundException, IOException, SQLException {
        double accessibility = 0;

        for (Feature feature : features) {
            try {
                double duration = getBestDuration(postCode,feature.getPostCode());
                accessibility += feature.getWeight()*calculateImpedance(duration, beta);
            } catch (Exception e) {
                e.printStackTrace();
                continue;
            }
            
        }

        return accessibility;
    }

    private double calculateImpedance(double distance, double beta) {
        return Math.pow(Math.E, -(beta*distance));
    }

    private double getBestDuration(PostCode postCode, PostCode destination) throws NoRouteFoundException, IOException, SQLException {
        // double walkDuration = calculateDurartion(postCode, destination, TransportType.WALK);
        // double bikeDuration = calculateDurartion(postCode, destination, TransportType.BIKE);
        // double busDuration = calculateDurartion(postCode, destination, TransportType.BUS);

        // return Math.min(walkDuration, Math.min(bikeDuration, busDuration));

        return calculateDurartion(postCode, destination, TransportType.WALK);
    }

    private double calculateDurartion(PostCode postCode, PostCode destination, TransportType selectedTransportationType) throws NoRouteFoundException, IOException, SQLException {
        LocalTime startTime = LocalTime.now(); // Replace with a number of times for a better result

        RouteConfig routeConfig = new RouteConfig(postCode, destination, selectedTransportationType, DistanceType.AERIAL,
                        RouteType.INDIRECT, startTime);

                // Calculate Route
                Router router = new Router(database);
                Route route = router.computeRoute(routeConfig, busNetworkManager);
        
        return route.getDistance();
    }
}
