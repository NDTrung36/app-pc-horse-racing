package com.trung.exception;

public class HorseCrawlerException extends RuntimeException {
    public HorseCrawlerException(String message) {
        super(message);
    }

    public HorseCrawlerException(String message, Throwable cause) {
        super(message, cause);
    }
}
