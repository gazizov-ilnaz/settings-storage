package com.gik.settingsstorage.desktop.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gik.settingsstorage.desktop.api.dto.ErrorDto;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Small async JSON client for the settings-storage REST API.
 */
public final class ApiClient {

    private static final ObjectMapper JSON = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final URI base;

    private volatile String token;
    private volatile Runnable onUnauthorized = () -> {
    };

    public ApiClient(URI base) {
        this.base = base;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setOnUnauthorized(Runnable callback) {
        this.onUnauthorized = callback == null ? () -> {
        } : callback;
    }

    public String token() {
        return token;
    }

    public <T> CompletableFuture<T> get(String path, Class<T> type) {
        return send(builder(path).GET().build(), body -> JSON.readValue(body, type));
    }

    public <T> CompletableFuture<T> get(String path, TypeReference<T> type) {
        return send(builder(path).GET().build(), body -> JSON.readValue(body, type));
    }

    public <T> CompletableFuture<T> post(String path, Object body, Class<T> type) {
        return send(jsonRequest(path, body, "POST"), response -> JSON.readValue(response, type));
    }

    public CompletableFuture<Void> post(String path, Object body) {
        return send(jsonRequest(path, body, "POST"), response -> null);
    }

    public CompletableFuture<Void> put(String path, Object body) {
        return send(jsonRequest(path, body, "PUT"), response -> null);
    }

    public CompletableFuture<Void> delete(String path) {
        return send(builder(path).DELETE().build(), response -> null);
    }

    private <T> CompletableFuture<T> send(HttpRequest request, BodyParser<T> parser) {
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    int status = response.statusCode();

                    if (status == 401) {
                        token = null;
                        onUnauthorized.run();
                    }

                    if (status < 200 || status >= 300) {
                        throw new ApiException(status, errorMessage(response.body(), status));
                    }

                    String body = response.body();
                    if (status == 204 || body == null || body.isBlank()) {
                        return null;
                    }

                    try {
                        return parser.parse(body);
                    } catch (IOException e) {
                        throw new ApiException(status, "Invalid server response: " + e.getMessage());
                    }
                });
    }

    private HttpRequest.Builder builder(String path) {
        var builder = HttpRequest.newBuilder(URI.create(base.toString() + path))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json");

        String currentToken = token;
        if (currentToken != null && !currentToken.isBlank()) {
            builder.header("Authorization", "Bearer " + currentToken);
        }

        return builder;
    }

    private HttpRequest jsonRequest(String path, Object body, String method) {
        try {
            String json = JSON.writeValueAsString(body);
            return builder(path)
                    .header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json))
                    .build();
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot serialize request body", e);
        }
    }

    private String errorMessage(String body, int status) {
        if (body != null && !body.isBlank()) {
            try {
                ErrorDto error = JSON.readValue(body, ErrorDto.class);
                if (error.message() != null && !error.message().isBlank()) {
                    return error.message().trim();
                }
            } catch (Exception ignored) {
                // Not a JSON error response: fall through to a status-based message.
            }
        }

        return switch (status) {
            case 400 -> "Bad request";
            case 401 -> "Authentication failed";
            case 403 -> "Access denied";
            case 404 -> "Not found";
            case 409 -> "Conflict";
            default -> "Request failed (HTTP " + status + ")";
        };
    }

    @FunctionalInterface
    private interface BodyParser<T> {
        T parse(String body) throws IOException;
    }
}
