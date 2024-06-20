package net.group6.transitor.backend.logic.Tests;

import java.util.List;

import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.logic.SocioEconomicChecker;
import net.group6.transitor.backend.models.postcode.PostCode;

public class SocioEconomicTesting {
    private DataFacade dataFacade;
    private double radius;

    public SocioEconomicTesting(double radius) {
        this.radius = radius;
    }

    public double[] getAverageValues() {

        try {
            dataFacade = new DataFacade(); // Ensure DataFacade is initialized
        } catch (Exception e) {
            System.err.println("Data Facade Couldn't Initialized");
        }

        double[] averageList = new double[3];

        double amenityCount = 0;
        double shopCount = 0;
        double tourismCount = 0;

        try {
            List<PostCode> postCodes = dataFacade.getAllPostCodes();
            for (PostCode postCode : postCodes) {
                SocioEconomicChecker checker = new SocioEconomicChecker(postCode.getPostalCode(), this.radius);

                amenityCount += checker.getAmenityCount();
                shopCount += checker.getShopCount();
                tourismCount += checker.getTourismCount();
            }

            int size = postCodes.size();

            double averageAmenity = amenityCount / size;
            double averageShop = shopCount / size;
            double averageTourism = tourismCount / size;

            averageList[0] = averageAmenity;
            averageList[1] = averageShop;
            averageList[2] = averageTourism;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return averageList;
    }


}
