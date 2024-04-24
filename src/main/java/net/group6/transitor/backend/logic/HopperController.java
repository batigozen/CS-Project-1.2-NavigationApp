package net.group6.transitor.backend.logic;

import com.graphhopper.GraphHopper;
import com.graphhopper.config.Profile;
import com.graphhopper.util.CustomModel;

import net.group6.transitor.utils.Config;

/**
 * HopperController
 * 
 * The HopperController class is used to manage the {@link GraphHopper} object
 * This class implements the Singleton pattern using double-checked locking.
 * See {@link HopperController#getHopper()} for details on the
 * singleton instance.
 *
 * @see <a href="https://refactoring.guru/design-patterns/singleton">Singleton
 *      Pattern on refactoring.guru</a>
 */
public class HopperController {
    private static GraphHopper hopper;

    public static GraphHopper getHopper(Config config) {
        if (hopper == null) {
            synchronized (GraphHopper.class) {
                if (hopper == null) {
                    hopper = createGraphHopperInstance(config);
                }
            }
        }
        return hopper;
    }

    /**
     * Creates and configures a GraphHopper instance with data from a specified OSM
     * file.
     *
     * @param osmFile The path to the OpenStreetMap (.osm) file.
     * @return A configured {@link GraphHopper} instance ready for routing.
     */
    private static GraphHopper createGraphHopperInstance(Config config) {

        GraphHopper hopper = new GraphHopper();
        hopper.setOSMFile(config.datasets.mapdata);
        hopper.setGraphHopperLocation("target/routing-graph-cache/");

        // Create a new custom model
        CustomModel customModel = new CustomModel();

        // Define the profiles
        Profile[] profiles = new Profile[] {
                new Profile("foot")
                        .setVehicle("foot")
                        .setWeighting("custom")
                        .setCustomModel(customModel),
                new Profile("bike")
                        .setVehicle("bike")
                        .setWeighting("custom")
                        .setCustomModel(customModel),
                new Profile("car")
                        .setVehicle("car")
                        .setWeighting("custom")
                        .setCustomModel(customModel)
        };
        hopper.setProfiles(profiles);
        hopper.importOrLoad();
        return hopper;
    }
}
