package com.trung.exception;

public class RaceListCrawlerException extends RuntimeException {
    public RaceListCrawlerException(String message) {
        super(message);
    }

    public RaceListCrawlerException(String message, Throwable cause) {
        super(message, cause);
    }
}
