package com.trung.exception;

public class SeleniumException extends HtmlFetchException {
    public SeleniumException(String message) {
        super(message);
    }

    public SeleniumException(String message, Throwable cause) {
        super(message, cause);
    }
}
