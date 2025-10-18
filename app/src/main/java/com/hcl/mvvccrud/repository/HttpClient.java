package com.hcl.mvvccrud.repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Cliente HTTP manual con soporte para JWT
 * Maneja peticiones GET, POST, PUT, DELETE con autenticación
 */
public class HttpClient {

    private static final int TIMEOUT = 15000; // 15 segundos

    /**
     * GET sin autenticación
     */
    public static String get(String urlString) throws Exception {
        return makeRequest(urlString, "GET", null, null);
    }

    /**
     * GET con token JWT
     */
    public static String getWithAuth(String urlString, String token) throws Exception {
        return makeRequest(urlString, "GET", null, token);
    }

    /**
     * POST sin autenticación
     */
    public static String post(String urlString, String jsonData) throws Exception {
        return makeRequest(urlString, "POST", jsonData, null);
    }

    /**
     * POST con token JWT
     */
    public static String postWithAuth(String urlString, String jsonData, String token) throws Exception {
        return makeRequest(urlString, "POST", jsonData, token);
    }

    /**
     * PUT con token JWT
     */
    public static String putWithAuth(String urlString, String jsonData, String token) throws Exception {
        return makeRequest(urlString, "PUT", jsonData, token);
    }

    /**
     * DELETE con token JWT
     */
    public static String deleteWithAuth(String urlString, String token) throws Exception {
        return makeRequest(urlString, "DELETE", null, token);
    }

    /**
     * Método genérico para hacer peticiones HTTP
     */
    private static String makeRequest(String urlString, String method,
                                      String jsonData, String token) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");

            // Agregar token JWT si existe
            if (token != null && !token.isEmpty()) {
                connection.setRequestProperty("Authorization", "Bearer " + token);
            }

            // Si hay datos, enviarlos
            if (jsonData != null && !jsonData.isEmpty()) {
                connection.setDoOutput(true);
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(connection.getOutputStream(), "UTF-8")
                );
                writer.write(jsonData);
                writer.flush();
                writer.close();
            }

            int responseCode = connection.getResponseCode();

            // Códigos exitosos
            if (responseCode >= 200 && responseCode < 300) {
                return readResponse(connection);
            } else {
                throw new Exception("Error HTTP " + responseCode);
            }

        } finally {
            connection.disconnect();
        }
    }

    /**
     * Lee la respuesta del servidor
     */
    private static String readResponse(HttpURLConnection connection) throws Exception {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), "UTF-8")
        );

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        return response.toString();
    }
}