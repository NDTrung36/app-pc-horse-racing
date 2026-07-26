package com.trung.exception;

public class ParseException extends CrawlerException {
    public ParseException(String message) {
        this(message, null, null, null);
    }

    public ParseException(String message, Throwable cause) {
        this(message, null, null, cause);
    }

    public ParseException(String message, String url, String entityType, Throwable cause) {
        super(message, url, entityType, cause);
    }
}
