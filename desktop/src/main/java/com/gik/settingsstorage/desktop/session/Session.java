package com.gik.settingsstorage.desktop.session;

import com.gik.settingsstorage.desktop.api.ApiClient;
import com.gik.settingsstorage.desktop.api.ApiException;
import com.gik.settingsstorage.desktop.api.dto.LoginRequest;
import com.gik.settingsstorage.desktop.api.dto.RegisterRequest;
import com.gik.settingsstorage.desktop.api.dto.TokenDto;
import com.gik.settingsstorage.desktop.api.dto.UserDto;
import com.gik.settingsstorage.desktop.ui.Fx;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.net.URI;
import java.util.concurrent.CompletableFuture;

/**
 * Holds the authenticated user and owns the API client for the current server.
 */
public final class Session {

    private final ObjectProperty<UserDto> currentUser = new SimpleObjectProperty<>();
    private final BooleanProperty busy = new SimpleBooleanProperty(false);

    private String baseUrl;
    private ApiClient api;

    public Session(String baseUrl) {
        setBaseUrl(baseUrl);
    }

    public ReadOnlyObjectProperty<UserDto> currentUserProperty() {
        return currentUser;
    }

    public UserDto currentUser() {
        return currentUser.get();
    }

    public ReadOnlyBooleanProperty busyProperty() {
        return busy;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public ApiClient api() {
        return api;
    }

    public boolean isAdmin() {
        UserDto user = currentUser.get();
        return user != null && user.isAdmin();
    }

    public void setBaseUrl(String url) {
        String normalized = normalize(url);

        if (normalized.equals(baseUrl) && api != null) {
            return;
        }

        baseUrl = normalized;
        api = new ApiClient(URI.create(normalized));
        api.setOnUnauthorized(() -> Fx.run(() -> currentUser.set(null)));
    }

    public CompletableFuture<UserDto> login(String url, String login, String password) {
        return authenticate(() -> api.post("/api/accounts/login",
                new LoginRequest(login, password), TokenDto.class), url);
    }

    public CompletableFuture<UserDto> register(String url, String email, String login, String password) {
        return authenticate(() -> api.post("/api/accounts/register",
                new RegisterRequest(email, login, password), TokenDto.class), url);
    }

    private CompletableFuture<UserDto> authenticate(TokenCall tokenCall, String url) {
        try {
            setBaseUrl(url);
        } catch (RuntimeException e) {
            return CompletableFuture.failedFuture(e);
        }

        setBusy(true);

        return tokenCall.call()
                .thenCompose(token -> {
                    if (token == null || token.token() == null || token.token().isBlank()) {
                        throw new ApiException(500, "The server returned an empty token.");
                    }
                    api.setToken(token.token());
                    return loadCurrentUser();
                })
                .whenComplete((user, error) -> setBusy(false));
    }

    public CompletableFuture<UserDto> loadCurrentUser() {
        return api.get("/api/users/me", UserDto.class)
                .thenApply(user -> {
                    Fx.run(() -> currentUser.set(user));
                    return user;
                });
    }

    public void logout() {
        api.setToken(null);
        Fx.run(() -> currentUser.set(null));
    }

    private void setBusy(boolean value) {
        Fx.run(() -> busy.set(value));
    }

    private static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Server URL is required.");
        }

        String value = raw.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }

        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid server URL: " + raw);
        }

        String scheme = uri.getScheme();
        boolean http = scheme != null
                && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"));

        if (!http || uri.getHost() == null) {
            throw new IllegalArgumentException(
                    "Server URL must look like http://host:port or https://host.");
        }

        return value;
    }

    @FunctionalInterface
    private interface TokenCall {
        CompletableFuture<TokenDto> call();
    }
}
