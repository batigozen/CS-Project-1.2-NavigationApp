package net.group6.transitor.backend.logic.Tests;

import java.util.List;

import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.logic.SocioEconomicChecker;
import net.group6.transitor.backend.models.postcode.PostCode;

public class SocioEconomicTesting {
    private static DataFacade dataFacade;

    static {
        try {
            dataFacade = new DataFacade(); // Ensure DataFacade is initialized
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        double amenityCount = 0;
        double shopCount = 0;
        double tourismCount = 0;

        try {
            List<PostCode> postCodes = dataFacade.getAllPostCodes(); // This method needs to be implemented in
                                                                     // DataFacade
            for (PostCode postCode : postCodes) {
                SocioEconomicChecker checker = new SocioEconomicChecker(postCode.getPostalCode(), 1.0); // Assume radius
                                                                                                        // is 1.0
                // km

                amenityCount += checker.getAmenityCount();
                shopCount += checker.getShopCount();
                tourismCount += checker.getTourismCount();
            }

            int size = postCodes.size();

            double averageAmenity = amenityCount / size;
            double averageShop = shopCount / size;
            double averageTourism = tourismCount / size;

            System.out.println("Average Amenity: " + averageAmenity + "\nAverage Shop: " + averageShop
                    + "\nAverage Tourism: " + averageTourism);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
