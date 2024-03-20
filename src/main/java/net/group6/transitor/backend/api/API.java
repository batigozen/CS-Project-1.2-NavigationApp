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

import net.group6.transitor.backend.models.PostCode;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;

public class API {
    private static final String API_URL = "https://computerscience.dacs.unimaas.nl";

    public static String sendGetRequest(String endpoint) throws IOException, URISyntaxException {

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

    public static String sendPostRequest(String endpoint, String postcode) throws IOException, URISyntaxException {
        endpoint = encodeEndpoint(endpoint);
        System.out.println(endpoint);
        URI uri = new URI(API_URL + endpoint);
        URL url = uri.toURL();

        String requestBody = "{\"postcode\": \"" + postcode + "\"}";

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

    public static PostCode returnPostCodeFromString(String postCodeInfo) {
        PostCode postcode = new PostCode();
        postCodeInfo = cleanString(postCodeInfo);
        System.out.println(postCodeInfo);
        String[] parts = postCodeInfo.split(",");
        for (String part : parts) {
            String[] keyValue = part.split(":");
            if(keyValue[0].equalsIgnoreCase("latitude")) postcode.setLatitude(Double.parseDouble(keyValue[1]));
            else if(keyValue[0].equalsIgnoreCase("longitude")) postcode.setLongitude(Double.parseDouble(keyValue[1]));
            else if(keyValue[0].equalsIgnoreCase("postcode")) {
                postcode.setPostalCode(keyValue[1]);
                int postcodeInt = getPostcodeNumber(keyValue[1]);
                postcode.setPostalCodeNumber(postcodeInt);
            }
        }
        return postcode;
    }

    public static String cleanString(String jsonString) {
        String cleanString = jsonString.replaceAll("[\\s\"]", "");
        cleanString = cleanString.substring(1, cleanString.length()- 1);
        return cleanString;
    }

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
}