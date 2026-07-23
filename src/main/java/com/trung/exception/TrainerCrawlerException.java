package com.trung.exception;

public class TrainerCrawlerException extends RuntimeException {
    public TrainerCrawlerException(String message) {
        super(message);
    }

    public TrainerCrawlerException(String message, Throwable cause) {
        super(message, cause);
    }
}
