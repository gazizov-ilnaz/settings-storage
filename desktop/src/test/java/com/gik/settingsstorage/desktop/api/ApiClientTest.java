package com.gik.settingsstorage.desktop.api;

import com.gik.settingsstorage.desktop.api.dto.LoginRequest;
import com.gik.settingsstorage.desktop.api.dto.TokenDto;
import com.gik.settingsstorage.desktop.api.dto.UserDto;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiClientTest {

    private static HttpServer server;
    private static URI base;

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

        server.createContext("/api/accounts/login", exchange -> {
            String body = read(exchange);
            if (!body.contains("\"login\":\"alice\"")) {
                respond(exchange, 400, "{\"status\":400,\"message\":\"Bad login\"}");
                return;
            }
            respond(exchange, 200, "{\"token\":\"test-token\"}");
        });

        server.createContext("/api/users/me", exchange -> {
            String authorization = exchange.getRequestHeaders().getFirst("Authorization");
            if (!"Bearer test-token".equals(authorization)) {
                respond(exchange, 401, "{\"status\":401,\"message\":\"Unauthorized\"}");
                return;
            }
            respond(exchange, 200, """
                    {"id":1,"login":"alice","email":"alice@example.com",
                     "role":"ADMIN","firstName":"Alice","lastName":"Admin"}
                    """);
        });

        server.createContext("/api/fail", exchange ->
                respond(exchange, 401, "{\"status\":401,\"message\":\"Invalid login or password\"}"));

        server.start();
        base = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    @Test
    void logsInAndLoadsCurrentUser() {
        var client = new ApiClient(base);

        TokenDto token = client.post("/api/accounts/login",
                new LoginRequest("alice", "secret"), TokenDto.class).join();

        assertEquals("test-token", token.token());

        client.setToken(token.token());
        UserDto user = client.get("/api/users/me", UserDto.class).join();

        assertEquals("alice", user.login());
        assertEquals("ADMIN", user.role());
        assertTrue(user.isAdmin());
        assertEquals("Alice Admin", user.displayName());
    }

    @Test
    void mapsBackendErrorAndClearsToken() {
        var client = new ApiClient(base);
        client.setToken("expired");

        CompletionException failure = assertThrows(CompletionException.class,
                () -> client.get("/api/fail", UserDto.class).join());

        assertTrue(failure.getCause() instanceof ApiException);
        var apiException = (ApiException) failure.getCause();
        assertEquals(401, apiException.status());
        assertEquals("Invalid login or password", apiException.getMessage());
        assertEquals(null, client.token());
    }

    private static String read(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
