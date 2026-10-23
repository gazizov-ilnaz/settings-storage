package com.gik.settingsstorage.desktop.ui;

import com.gik.settingsstorage.desktop.api.ApiException;

import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

public final class Errors {

    private Errors() {
    }

    public static String humanize(Throwable error) {
        Throwable cause = unwrap(error);

        if (cause instanceof ApiException apiException) {
            return apiException.getMessage();
        }
        if (cause instanceof ConnectException) {
            return "Cannot reach the server. Check the server URL and your connection.";
        }
        if (cause instanceof HttpTimeoutException) {
            return "The server did not respond in time.";
        }

        String message = cause.getMessage();
        return message == null || message.isBlank()
                ? cause.getClass().getSimpleName()
                : message;
    }

    private static Throwable unwrap(Throwable error) {
        Throwable current = error;

        while ((current instanceof CompletionException || current instanceof ExecutionException)
                && current.getCause() != null) {
            current = current.getCause();
        }

        return current;
    }
}
