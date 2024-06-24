package net.group6.transitor.utils;

import net.group6.transitor.backend.models.socioeconomic.SocioEconomicArea;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVExporter {

    public static void exportSocioEconomicAreasToCsv(String filePath, List<SocioEconomicArea> areas) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write the header
            writer.write("PostCode,PostCodeNumber,Longitude,Latitude,Score");
            writer.newLine();

            // Write each SocioEconomicArea
            for (SocioEconomicArea area : areas) {
                PostCode postCode = area.getPostCode();
                double score = area.getScore();
                Coordinate coordinate = postCode.getCoordinate();
                
                writer.write(String.format("%s,%d,%.6f,%.6f,%.2f",
                        postCode.getPostalCode(),
                        postCode.getPostalCodeNumber(),
                        coordinate.getLongitude(),
                        coordinate.getLatitude(),
                        score));
                writer.newLine();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
