package io.github.rikkakawaii0612.rikkabot.osu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

public class OsuAPI {
    private static final String TOKEN_URL = "https://osu.ppy.sh/oauth/token";
    private static final String API_BASE_URL = "https://osu.ppy.sh/api/v2/";

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static String accessToken;

    private static String getAccessToken(String clientId, String clientSecret) throws Exception {
        if (accessToken != null) {
            return accessToken;
        }

        String requestBody = String.format(
                "{\"client_id\":\"%s\",\"client_secret\":\"%s\",\"grant_type\":\"client_credentials\",\"scope\":\"public\"}",
                clientId, clientSecret
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to get access token. Status code: " + response.statusCode());
        }

        JsonNode jsonNode = OBJECT_MAPPER.readTree(response.body());
        return accessToken = jsonNode.get("access_token").asText();
    }

    private static final String CLIENT_ID = "49519";
    private static final String CLIENT_SECRET = "HNebZPSH2aksZwyn3Lo4O67lVO3xtkfoTjh5FTin";

    // you don't need to add prefix API_BASE_URL
    public static Optional<JsonNode> post(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_BASE_URL + url))
                    .header("Authorization", "Bearer " + getAccessToken(CLIENT_ID, CLIENT_SECRET))
                    .header("x-api-version", "20250410")
                    .GET()
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return Optional.empty();
            }

            return Optional.ofNullable(OBJECT_MAPPER.readTree(response.body()));

        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
