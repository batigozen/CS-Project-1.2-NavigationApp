package net.group6.transitor.backend.database;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;

import lombok.Getter;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.backend.models.socioeconomic.Feature;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GeoJSONReader {
    private List<Feature> features;

    @Getter
    private HikariDataSource postcodesDataSource;

    public GeoJSONReader(HikariDataSource postcodesDataSource) throws SQLException, IOException {       
        this.postcodesDataSource = postcodesDataSource;
    }

    public List<Feature> readGeoJSON(String filePath) {
        this.features = new ArrayList<>(); 
        ObjectMapper objectMapper = new ObjectMapper();
        File file = new File(filePath);

        try {
            JsonNode rootNode = objectMapper.readTree(file);
            JsonNode featuresNode = rootNode.path("features");

            String fileName = Paths.get(filePath).getFileName().toString().split("\\.")[0];

            if (featuresNode.isArray()) {
                for (JsonNode featureNode : featuresNode) {
                    JsonNode propertiesNode = featureNode.path("properties");
                    JsonNode geometryNode = featureNode.path("geometry");

                    Coordinate coordinate = new Coordinate();
                    if (geometryNode.path("coordinates").isArray()) {
                        coordinate.setLongitude(geometryNode.path("coordinates").get(0).asDouble());
                        coordinate.setLatitude(geometryNode.path("coordinates").get(1).asDouble());
                    }
                    String postCode = SQLInterface.getClosestPostcode(postcodesDataSource, coordinate);

                    Iterator<String> propertyNames = propertiesNode.fieldNames();
                    while (propertyNames.hasNext()) {
                        String propertyName = propertyNames.next();
                        if (propertyName.equals(fileName)) {
                            String propertyValue = propertiesNode.path(propertyName).asText();
                            Feature feature = new Feature(propertyValue, postCode);
                            features.add(feature);
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return features;
    }
}