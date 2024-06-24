package net.group6.transitor.utils;

import java.util.List;

import net.group6.transitor.backend.models.socioeconomic.SocioEconomicArea;

public class Sats {
    public static double calculateStandardDeviation(List<SocioEconomicArea> data) {
        // Calculate the mean (average)
        double sum = 0.0;
        for (SocioEconomicArea num : data) {
            sum += num.getScore();
        }
        double mean = sum / data.size();
        
        // Calculate the variance
        double varianceSum = 0.0;
        for (SocioEconomicArea num : data) {
            varianceSum += Math.pow(num.getScore() - mean, 2);
        }
        double variance = varianceSum / data.size();
        
        // Calculate the standard deviation
        return Math.sqrt(variance);
    }
    public static double calculateMean(List<SocioEconomicArea> data) {
        double sum = 0.0;
        for (SocioEconomicArea num : data) {
            sum += num.getScore();
        }
        return sum / data.size();
    }


}
