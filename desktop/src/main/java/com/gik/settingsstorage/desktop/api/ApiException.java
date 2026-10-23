package com.gik.settingsstorage.desktop.api;

/**
 * An error returned by the backend or a transport failure with an HTTP-like status.
 */
public final class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
