package com.trung.exception;

public class RaceCrawlerException extends RuntimeException {
    public RaceCrawlerException(String message) {
        super(message);
    }

    public RaceCrawlerException(String message, Throwable cause) {
        super(message, cause);
    }
}
