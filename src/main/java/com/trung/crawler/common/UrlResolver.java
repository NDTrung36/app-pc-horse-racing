package com.trung.crawler.common;

import java.net.URI;

public final class UrlResolver {

    private UrlResolver() {
    }

    public static String resolve(String baseUrl, String rawHref) {
        if (rawHref == null || rawHref.isBlank()) {
            return null;
        }

        return URI.create(baseUrl).resolve(rawHref).toString();
    }
}
