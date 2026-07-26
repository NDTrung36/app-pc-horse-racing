package com.trung.exception;

public class BackendApiException extends CrawlerException {
    private final Integer statusCode;
    private final String responseBody;

    public BackendApiException(String message) {
        this(message, null, null, null, null, null);
    }

    public BackendApiException(String message, Throwable cause) {
        this(message, null, null, cause, null, null);
    }

    public BackendApiException(String message, String url, String entityType, Throwable cause) {
        this(message, url, entityType, cause, null, null);
    }

    public BackendApiException(String message, String url, String entityType, Throwable cause, Integer statusCode, String responseBody) {
        super(message, url, entityType, cause);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
