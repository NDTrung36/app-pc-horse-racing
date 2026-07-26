package com.trung.exception;

public class HtmlFetchException extends CrawlerException {
    public HtmlFetchException(String message) {
        this(message, null, null, null);
    }

    public HtmlFetchException(String message, Throwable cause) {
        this(message, null, null, cause);
    }

    public HtmlFetchException(String message, String url, String entityType, Throwable cause) {
        super(message, url, entityType, cause);
    }
}
