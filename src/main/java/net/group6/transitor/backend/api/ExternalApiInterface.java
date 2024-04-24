package net.group6.transitor.backend.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.group6.transitor.backend.errors.PostcodeNotFoundException;
import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.errors.ServiceDownException;
import net.group6.transitor.backend.logic.ConfigController;
import net.group6.transitor.backend.logic.RateLimitController;
import net.group6.transitor.backend.models.postcode.PostCode;
import net.group6.transitor.backend.models.routing.Coordinate;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Logger;
import net.group6.transitor.utils.Config.ApiProperties;
import net.group6.transitor.utils.Utils;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.net.UnknownHostException;

/**
 * API
 * 
 * The API class is used to communicate with the backend API
 * 
 * @attribute API_URL The URL of the API
 * @attribute rateLimiter The rate limiter object
 */
public class ExternalApiInterface {
    protected final RateLimiter rateLimiter;
    protected Config config;

    /**
     * Constructor
     * 
     * @param config The configuration object
     */
    public ExternalApiInterface() {
        this.config = ConfigController.getConfig();
        this.rateLimiter = RateLimitController.getRateLimiter();
    }

    /**
     * Get the coordinates of a postcode.
     * Sends either a GET or POST request based on the configuration.
     * The dev API is used for testing, which responds to a GET request,
     * while the prod API is used for the actual application, which responds to a
     * POST request.
     * The response is then parsed and returned as a PostCode object.
     * 
     * @param postcode The postcode to get the coordinates for
     * @return The PostCode object with the requested information
     * @throws IOException
     * @throws URISyntaxException
     * @throws RateLimitExcededException
     * @throws ServiceDownException
     */
    public PostCode getPostCode(String postcode)
            throws IOException, URISyntaxException, RateLimitExcededException, ServiceDownException,
            PostcodeNotFoundException {
        ApiProperties properties = Config.getApiParameters(config);

        try {
            if (properties.method.equals("GET")) {
                Logger.debug("Sending a GET request to the API");
                String response = sendGetRequest(properties, postcode);
                return parseResponse(response);
            } else {
                Logger.debug("Sending a POST request to the API");
                String response = sendPostRequest(properties, postcode);
                return parseResponse(response);
            }
        } catch (UnknownHostException e) {
            throw new ServiceDownException(
                    "The API service (%s) is down".formatted(Config.getApiParameters(config).url));
        }

    }

    /**
     * Send a POST request to the API
     * 
     * @param requestParameters The parameters of the request
     * @param postcode          The postcode to get the information for
     * @return The response from the API
     * 
     * @throws IOException
     * @throws URISyntaxException
     * @throws RateLimitExcededException
     * @throws ServiceDownException
     */
    private String sendPostRequest(ApiProperties requestParameters, String postcode)
            throws IOException, URISyntaxException, RateLimitExcededException, ServiceDownException,
            PostcodeNotFoundException {

        // Rate Limiting
        if (!rateLimiter.allowRequest()) {
            throw new RateLimitExcededException("Rate limit exceeded");
        }

        URI uri = new URI(requestParameters.url + encodeEndpoint(requestParameters.endpoint));
        URL url = uri.toURL();

        String requestBody = requestParameters.body.replace("{postcode}", postcode);

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setRequestMethod(requestParameters.method);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.setConnectTimeout(config.connectionTimeout.connectTimeout); // Set connection timeout to 5000
                                                                                   // milliseconds
            connection.setReadTimeout(config.connectionTimeout.readTimeout); // Set read timeout to 5000 milliseconds

            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(requestBody.getBytes());
                outputStream.flush();
            }

            return processConnection(connection, config);
        } finally {
            connection.disconnect(); // Ensure the connection is closed after the request
        }
    }

    /**
     * Send a GET request to the API
     * Used for testing --> Calls the test API, which responds to a GET request
     * 
     * @param requestParameters The parameters of the request
     * @param postcode          The postcode to get the information for
     * @return The response from the API
     * 
     * @throws IOException
     * @throws URISyntaxException
     * @throws RateLimitExcededException
     * @throws ServiceDownException
     */
    private String sendGetRequest(ApiProperties requestParameters, String postcode)
            throws IOException, URISyntaxException, RateLimitExcededException, ServiceDownException,
            PostcodeNotFoundException {

        // Rate Limiting
        if (!rateLimiter.allowRequest()) {
            throw new RateLimitExcededException("Rate limit exceeded");
        }

        // Build the complete URL with parameters
        String endpoint = requestParameters.endpoint.replace("{postcode}", postcode);
        URI uri = new URI(requestParameters.url + encodeEndpoint(endpoint));
        URL url = uri.toURL();

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setConnectTimeout(config.connectionTimeout.connectTimeout); // Set connection timeout to 5000
                                                                                   // milliseconds
            connection.setReadTimeout(config.connectionTimeout.readTimeout); // Set read timeout to 5000 milliseconds

            return processConnection(connection, config);
        } finally {
            connection.disconnect(); // Ensure the connection is closed after the request
        }
    }

    /**
     * Process the connection and return the response, or raise the
     * appropriate errors
     * 
     * @param connection The connection to process
     * @return The response from the API
     * @throws IOException
     * @throws RateLimitExcededException
     * @throws ServiceDownException
     */
    private static String processConnection(HttpURLConnection connection, Config config)
            throws IOException, RateLimitExcededException, ServiceDownException, PostcodeNotFoundException {
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();
            }
        } else if (responseCode == 429) {
            throw new RateLimitExcededException("Rate limit exceeded");

        } else if (config.environment.equals("prod") && responseCode == 404) {
            throw new ServiceDownException("The API service is down");
        } else if (config.environment.equals("dev") && responseCode == 404) {
            throw new PostcodeNotFoundException(
                    "Postcode not found in API (%s)".formatted(Config.getApiParameters(config).url));
        } else {
            // Improved error handling for non-OK responses
            String errorMessage = "POST request failed with response code: " + responseCode;
            if (connection.getErrorStream() != null) {
                try (BufferedReader errorReader = new BufferedReader(
                        new InputStreamReader(connection.getErrorStream()))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    errorMessage += ". Error message: " + errorResponse.toString();
                }
            }
            throw new IOException(errorMessage);
        }
    }

    /**
     * Parse the response from the API
     * 
     * @param postCodeInfo The response from the API
     * @return PostCode object with the retrieved information
     */
    private static PostCode parseResponse(String response) {
        response = cleanString(response);
        HashMap<String, String> responseMap = new HashMap<>();
        String[] pieces = response.split(",");

        for (String piece : pieces) {
            String label = piece.substring(0, piece.indexOf(":"));
            String value = piece.substring(piece.indexOf(":") + 1);
            responseMap.put(label.toLowerCase().replace("al", ""), value);
        }

        double latitude = Double.parseDouble(responseMap.get("latitude"));
        double longitude = Double.parseDouble(responseMap.get("longitude"));
        String postcode = responseMap.get("postcode");
        int postcodeNumber = Utils.getPostalCodeNumber(postcode);

        return new PostCode(postcode, postcodeNumber, new Coordinate(latitude, longitude));
    }

    /**
     * Clean the string from the API response
     * 
     * @param jsonString The string to clean
     * @return The cleaned string
     */
    public static String cleanString(String jsonString) {
        String cleanString = jsonString.replaceAll("[\\s\"]", "");
        cleanString = cleanString.substring(1, cleanString.length() - 1);
        return cleanString;
    }

    /**
     * Encode the endpoint
     * 
     * @param endpoint The endpoint to encode
     * @return The encoded endpoint
     */
    private static String encodeEndpoint(String endpoint) {
        String encodedEndpoint = endpoint;
        Pattern pattern = Pattern.compile("\\{([^}]*)\\}");
        Matcher matcher = pattern.matcher(endpoint);
        while (matcher.find()) {
            String curlyContent = matcher.group(1);
            String encodedCurlyContent = URLEncoder.encode(curlyContent, StandardCharsets.UTF_8);
            encodedEndpoint = encodedEndpoint.replace("{" + curlyContent + "}", encodedCurlyContent);
        }
        return encodedEndpoint;
    }
}