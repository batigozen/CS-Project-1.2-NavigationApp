package net.group6.transitor.backend.logic.Tests;

import java.util.List;
import java.io.FileWriter;
import java.io.PrintWriter;

import net.group6.transitor.backend.database.DataFacade;
import net.group6.transitor.backend.logic.SocioEconomicChecker;
import net.group6.transitor.backend.models.postcode.PostCode;

public class AverageValueCalculator {
    private static DataFacade dataFacade;

    static {
        try {
            dataFacade = new DataFacade(); // Ensure DataFacade is initialized
        } catch (Exception e) {
            System.err.println("Data Facade Couldn't Initialized");
        }
    }

    public static void writeAverageValues() {

        double[] list = { 0.25, 0.50, 0.75, 1.0, 2.0, 3.0, 4.0, 5.0 };

        try (PrintWriter writer = new PrintWriter(new FileWriter("average_values.txt"))) {

            for (int i = 0; i < list.length; i++) {
                double amenityCount = 0;
                double shopCount = 0;
                double tourismCount = 0;

                try {
                    List<PostCode> postCodes = dataFacade.getAllPostCodes();
                    for (PostCode postCode : postCodes) {
                        SocioEconomicChecker checker = new SocioEconomicChecker(postCode.getPostalCode(), list[i]);

                        amenityCount += checker.getAmenityCount();
                        shopCount += checker.getShopCount();
                        tourismCount += checker.getTourismCount();
                    }

                    int size = postCodes.size();

                    double averageAmenity = amenityCount / size;
                    double averageShop = shopCount / size;
                    double averageTourism = tourismCount / size;

                    writer.printf("%.2f, %.2f, %.2f, %.2f%n", list[i], averageAmenity, averageShop, averageTourism);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }

    public static void writeSocioMeasures() {
        double[] list = { 0.25, 0.50, 0.75, 1.0, 2.0, 3.0, 4.0, 5.0 };

        try (PrintWriter writer = new PrintWriter(new FileWriter("socio_measures.txt"))) {

            List<PostCode> postCodes = dataFacade.getAllPostCodes();
            for (PostCode postCode : postCodes) {
                for (double radius : list) {
                    SocioEconomicChecker checker = new SocioEconomicChecker(postCode.getPostalCode(), radius);

                    int amenityCount = checker.getAmenityCount();
                    int shopCount = checker.getShopCount();
                    int tourismCount = checker.getTourismCount();

                    writer.printf("%.2f, %s, %d, %d, %d%n", radius, postCode.getPostalCode(), amenityCount, shopCount,
                            tourismCount);
                }
            }
        } catch (Exception e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        AverageValueCalculator.writeSocioMeasures();
    }
}
