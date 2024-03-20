package net.group6.transitor.backend.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

public class API {
    private static final String API_URL = "https://api.example.com";

<<<<<<< HEAD:transitor/src/main/java/net/group6/transitor/backend/api/API.java
    // public PostCode getPostCode(String postCode) throws IOException, URISyntaxException {
    //     String response = sendGetRequest("/postcode/" + postCode);
    //     return new PostCode(response);
=======
    // public PostCode getPostCode(String postCode) throws IOException,
    // URISyntaxException {
    // String response = sendGetRequest("/postcode/" + postCode);
    // return new PostCode(response);
>>>>>>> 618d4057a2b95248f793cef958930eac66718109:src/main/java/net/group6/transitor/backend/api/API.java
    // }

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

    public static String sendPostRequest(String endpoint, String requestBody) throws IOException, URISyntaxException {
        URI uri = new URI(API_URL + endpoint);
        URL url = uri.toURL();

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
}
