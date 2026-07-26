package com.trung.exception;

public abstract class CrawlerException extends RuntimeException {
    private final String url;
    private final String entityType;

    protected CrawlerException(String message, String url, String entityType, Throwable cause) {
        super(message, cause);
        this.url = url;
        this.entityType = entityType;
    }

    public String getUrl() {
        return url;
    }

    public String getEntityType() {
        return entityType;
    }
}
