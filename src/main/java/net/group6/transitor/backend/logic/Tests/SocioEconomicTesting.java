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

    public void getBestCity() {
        try {
            dataFacade = new DataFacade();
        } catch (Exception e) {
            System.err.println("Data Facade Couldn't Initialized");
        }

        double maxScore = 0;
        String maxPostCode = "";

        try {
            List<PostCode> postCodes = dataFacade.getAllPostCodes();
            for (PostCode postCode : postCodes) {
                SocioEconomicChecker checker = new SocioEconomicChecker(postCode.getPostalCode(), this.radius);
                if (checker.getScoreTwo() > maxScore) {
                    maxScore = checker.getScoreTwo();
                    maxPostCode = checker.getPostCode();
                }
            }

            System.out.println("Max is " + maxPostCode + " with " + maxScore + " score.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getWorstCity() {
        try {
            dataFacade = new DataFacade();
        } catch (Exception e) {
            System.err.println("Data Facade Couldn't Initialized");
        }

        double minScore = Integer.MAX_VALUE;
        String maxPostCode = "";

        try {
            List<PostCode> postCodes = dataFacade.getAllPostCodes();
            for (PostCode postCode : postCodes) {
                SocioEconomicChecker checker = new SocioEconomicChecker(postCode.getPostalCode(), this.radius);
                if (checker.getScoreTwo() < minScore) {
                    minScore = checker.getScoreTwo();
                    maxPostCode = checker.getPostCode();
                }
            }

            System.out.println("Min is " + maxPostCode + " with " + minScore + " score.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void scoreForAll() {
        try {
            dataFacade = new DataFacade();
        } catch (Exception e) {
            System.err.println("Data Facade Couldn't Initialized");
        }

        try {
            List<PostCode> postCodes = dataFacade.getAllPostCodes();
            for (PostCode postCode : postCodes) {
                SocioEconomicChecker checker = new SocioEconomicChecker(postCode.getPostalCode(), this.radius);
                String curretnPostcode = checker.getPostCode();
                double currentScore = checker.getRankTwo();

                System.out.println(curretnPostcode + ": " + currentScore);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void main(String[] args) {
        SocioEconomicTesting test = new SocioEconomicTesting(1);

        test.getWorstCity();
    }

}
