package net.group6.transitor.backend.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.group6.transitor.backend.errors.RateLimitExcededException;
import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;
import net.group6.transitor.utils.Config;
import net.group6.transitor.utils.Config.ApiProperties;
import net.group6.transitor.utils.Utils;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;

/**
 * API
 * 
 * The API class is used to communicate with the backend API
 * 
 * @attribute API_URL The URL of the API
 * @attribute rateLimiter The rate limiter object
 */
public class API {
    public final RateLimiter rateLimiter;
    private final Config config;

    /**
     * Constructor
     * 
     * @param config The configuration object
     */
    public API(Config config) {
        this.config = config;
        this.rateLimiter = RateLimitManager.getRateLimiter(config);
    }

    /**
     * Get the coordinates of a postcode
     * 
     * @param postcode The postcode to get the coordinates for
     * @return The PostCode object with the requested information
     * @throws IOException
     * @throws URISyntaxException
     */
    public PostCode getPostCode(String postcode)
            throws IOException, URISyntaxException, RateLimitExcededException {
        ApiProperties properties = Config.getApiParameters(config);
        String response = sendPostRequest(properties, postcode);
        return parseResponse(response);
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
     */
    private String sendPostRequest(ApiProperties requestParameters, String postcode)
            throws IOException, URISyntaxException, RateLimitExcededException {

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
        } finally {
            connection.disconnect(); // Ensure the connection is closed after the request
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

        String latitude = response.substring(response.indexOf("latitude") + 9,
                response.indexOf("longitude") - 1);
        String longitude = response.substring(response.indexOf("longitude") + 10,
                response.indexOf("postcode") - 1);
        String postalCode = response.substring(response.indexOf("postcode") + 9);

        return new PostCode(postalCode, Utils.getPostalCodeNumber(postalCode),
                new Coordinate(Double.parseDouble(latitude), Double.parseDouble(longitude)));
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