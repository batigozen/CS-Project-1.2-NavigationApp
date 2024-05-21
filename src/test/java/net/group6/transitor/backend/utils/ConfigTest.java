package net.group6.transitor.backend.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import net.group6.transitor.utils.*;
import net.group6.transitor.utils.Config; 

public class ConfigTest {
    private Config config;

    @BeforeEach
    public void setUp() {
        config = new Config();
        // Initialize the config object with some test data
        config.environment = "dev";
        config.loggingLevel = 1;
        config.dev = new Config.Environment();
        config.dev.api = new Config.ApiProperties();
        config.dev.api.url = "http://localhost:8080/api";
    }

    @Test
    public void testGetApiParameters() {
        Config.ApiProperties apiProperties = Config.getApiParameters(config);
        assertEquals("http://localhost:8080/api", apiProperties.url);
    }

    @Test
    public void testGetApiParametersProd() {
        config.environment = "prod";
        config.prod = new Config.Environment();
        config.prod.api = new Config.ApiProperties();
        config.prod.api.url = "http://localhost:8080/api/prod";
        Config.ApiProperties apiProperties = Config.getApiParameters(config);
        assertEquals("http://localhost:8080/api/prod", apiProperties.url);
    }

}
