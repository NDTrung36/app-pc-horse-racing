package com.trung.exception;

public class MappingException extends CrawlerException {
    public MappingException(String message) {
        this(message, null, null, null);
    }

    public MappingException(String message, Throwable cause) {
        this(message, null, null, cause);
    }

    public MappingException(String message, String url, String entityType, Throwable cause) {
        super(message, url, entityType, cause);
    }
}
