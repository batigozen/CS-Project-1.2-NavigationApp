package net.group6.transitor.utils;

/**
 * Config
 * 
 * The Config class is used to store the configuration of the application
 * 
 * @attribute environment The environment of the application. Can be either
 *            'dev' or 'prod'
 * @attribute dev The configuration for the development environment
 * @attribute prod The configuration for the production environment
 * @attribute rateLimit The rate limit configuration
 * @attribute datasets The datasets configuration
 */
public class Config {
    public String environment;
    public int loggingLevel;
    public Environment dev;
    public Environment prod;
    public Calculator   calculator;
    public RateLimit rateLimit;
    public ConnectionTimeout connectionTimeout;
    public Datasets datasets;
    public Map map;

    public static ApiProperties getApiParameters(Config config) {
        return config.environment.equals("dev") ? config.dev.api : config.prod.api;
    }

    public static class Environment {
        public ApiProperties api;
        public Database database;
    }

    /**
     * ApiProperties
     * 
     * The ApiProperties class is used to store the properties of the API
     * 
     * @attribute url The URL of the API
     * @attribute endpoint The endpoint of the API
     * @attribute method The method of the API, either 'GET' or 'POST'
     * @attribute body The body of the API request
     */
    public static class ApiProperties {
        public String url;
        public String endpoint;
        public String method;
        public String body; // only relevant in 'prod' environment
    }

    public static class Database {
        public String path;
    }

    public static class RateLimit {
        public int dailyCapacity;
        public int hourlyCapacity;
        public int minuteCapacity;
        public int fiveSecondCapacity;
    }

    public static class Calculator {
        public String algorithm;
        public String heuristic;
        public double busStopRadius;
        public double walkingSpeed;
        public double cyclingSpeed;
        public double busSpeed;
        public boolean useConnections;
    }

    public static class ConnectionTimeout {
        public int connectTimeout;
        public int readTimeout;
    }

    public static class Datasets {
        public String demographics;
        public GeoJson geojson;
        public Gfts gtfs;
        public String mapdata;
        public Postcodes postcodes;
    }

    public static class GeoJson {
        public String amenity;
        public String shop;
        public String tourism;
    }

    public static class Gfts {
        public String agency;
        public String calendarDates;
        public String feed_info;
        public String routes;
        public String shapes;
        public String stopTimes;
        public String stops;
        public String transfers;
        public String trips;
    }

    public static class Postcodes {
        public String generalDistrictPath;
        public String districts;
        public String postcodes;
    }

    public static class Map {
        public String img;
        public Coordinates coordinates;
    }

    public static class Coordinates {
        public Start start;
        public End end;
    }

    public static class Start {
        public double longitude;
        public double latitude;
    }

    public static class End {
        public double longitude;
        public double latitude;
    }
}