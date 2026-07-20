package com.trung.exception;

public class CalendarCrawlerException extends RuntimeException {
    public CalendarCrawlerException(String message) {
        super(message);
    }

    public CalendarCrawlerException(String message, Throwable cause) {
        super(message, cause);
    }
}
