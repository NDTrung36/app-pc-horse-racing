package com.trung.exception;

public class CalendarCrawlerException extends ParseException {
    public CalendarCrawlerException(String message) {
        super(message);
    }

    public CalendarCrawlerException(String message, Throwable cause) {
        super(message, cause);
    }
}
