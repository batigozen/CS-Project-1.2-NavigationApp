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

import net.group6.transitor.backend.models.Coordinate;
import net.group6.transitor.backend.models.PostCode;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;

/**
 * API
 * 
 * The API class is used to communicate with the backend API
 * 
 * @attribute API_URL The URL of the API
 */
public class API {
    private static final String API_URL = "https://computerscience.dacs.unimaas.nl";

    /**
     * Get the coordinates of a postcode
     * 
     * @param postcode The postcode to get the coordinates for
     * @return The coordinates of the postcode
     * @throws IOException
     * @throws URISyntaxException
     */
    public static PostCode getPostCode(String postcode) throws IOException, URISyntaxException {
        String response = sendPostRequest("/get_coordinates", postcode);
        return parseResponse(response);
    }

    /**
     * Send a GET request to the API
     * 
     * @param endpoint The endpoint to send the request to
     * @return Response
     * @throws IOException
     * @throws URISyntaxException
     */
    private static String sendGetRequest(String endpoint) throws IOException, URISyntaxException {

        URI uri = new URI(API_URL + endpoint);
        URL url = uri.toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            return response.toString();
        } else {
            throw new IOException("GET request failed with response code: " + responseCode);
        }
    }

    /**
     * Send a POST request to the API
     * 
     * @param endpoint The endpoint to send the request to
     * @param postcode The postcode to send with the request
     * @return Response
     * @throws IOException
     * @throws URISyntaxException
     */
    private static String sendPostRequest(String endpoint, String postcode) throws IOException, URISyntaxException {
        // endpoint = encodeEndpoint(endpoint);
        System.out.println(endpoint);
        URI uri = new URI(API_URL + endpoint);
        URL url = uri.toURL();
        System.out.println(url.toString());

        String requestBody = "{\"postcode  \": \"" + postcode + "\"}";

        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);

        OutputStream outputStream = connection.getOutputStream();
        outputStream.write(requestBody.getBytes());
        outputStream.flush();
        outputStream.close();

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            return response.toString();
        } else {
            throw new IOException("POST request failed with response code: " + responseCode);
        }
    }

    /**
     * Parse the response from the API
     * 
     * @param postCodeInfo The response from the API
     * @return The coordinates of the postcode
     */
    private static PostCode parseResponse(String postCodeInfo) {
        postCodeInfo = cleanString(postCodeInfo);
        System.out.println(postCodeInfo);

        String latitude = postCodeInfo.substring(postCodeInfo.indexOf("latitude") + 9,
                postCodeInfo.indexOf("longitude") - 1);
        String longitude = postCodeInfo.substring(postCodeInfo.indexOf("longitude") + 10,
                postCodeInfo.indexOf("postcode") - 1);
        String postalCode = postCodeInfo.substring(postCodeInfo.indexOf("postcode") + 10);

        return new PostCode(postalCode, getPostcodeNumber(postalCode), new Coordinate(Double.parseDouble(latitude),
                Double.parseDouble(longitude)));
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
     * Get the numeric part of a postcode
     * 
     * @param postcode The postcode to get the number from
     * @return The numeric part of the postcode
     */
    public static int getPostcodeNumber(String postcode) {
        StringBuilder numericPartBuilder = new StringBuilder();
        for (char c : postcode.toCharArray()) {
            if (Character.isDigit(c)) {
                numericPartBuilder.append(c);
            } else {
                break;
            }
        }
        String numericPart = numericPartBuilder.toString();
        int numericValue = Integer.parseInt(numericPart);
        return numericValue;
    }

    private static String encodeEndpoint(String endpoint) {
        String encodedEndpoint = "";
        Pattern pattern = Pattern.compile("\\{([^}]*)\\}");
        Matcher matcher = pattern.matcher(endpoint);
        while (matcher.find()) {
            String curlyContent = matcher.group(1);
            curlyContent = "{" + curlyContent + "}";
            encodedEndpoint = endpoint.replace(curlyContent, URLEncoder.encode(curlyContent, StandardCharsets.UTF_8));
        }
        return encodedEndpoint;
    }

    /**
     * Test the API
     * 
     * @param args The arguments
     */
    public static void main(String[] args) {
        try {
            PostCode postcode = getPostCode("6211LX");
            System.out.println(postcode);
        } catch (IOException | URISyntaxException e) {
            e.printStackTrace();
        }
    }
}