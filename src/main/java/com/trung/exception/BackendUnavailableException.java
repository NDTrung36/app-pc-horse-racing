package com.trung.exception;

public class BackendUnavailableException extends CrawlerException {
    public BackendUnavailableException(String message) {
        this(message, null, null, null);
    }

    public BackendUnavailableException(String message, Throwable cause) {
        this(message, null, null, cause);
    }

    public BackendUnavailableException(String message, String url, String entityType, Throwable cause) {
        super(message, url, entityType, cause);
    }
}
