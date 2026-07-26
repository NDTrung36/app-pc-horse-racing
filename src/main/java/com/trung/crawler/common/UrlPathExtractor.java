package com.trung.crawler.common;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public final class UrlPathExtractor {
    private UrlPathExtractor() {
    }

    public static String extractQueryParam(String url, String paramName) {
        if (url == null || url.isBlank() || paramName == null || paramName.isBlank()) {
            return null;
        }

        String query = URI.create(url).getRawQuery();
        if (query == null || query.isBlank()) {
            return null;
        }

        StringBuilder currentKey = new StringBuilder();
        StringBuilder currentValue = new StringBuilder();
        boolean readingKey = true;

        for (int i = 0; i < query.length(); i++) {
            char ch = query.charAt(i);

            if (ch == '=' && readingKey) {
                readingKey = false;
                continue;
            }

            if (ch == '&') {
                if (paramName.contentEquals(currentKey)) {
                    return currentValue.toString();
                }
                currentKey.setLength(0);
                currentValue.setLength(0);
                readingKey = true;
                continue;
            }

            if (readingKey) {
                currentKey.append(ch);
            } else {
                currentValue.append(ch);
            }
        }

        if (paramName.contentEquals(currentKey)) {
            return currentValue.toString();
        }

        return null;
    }

    public static String extractPathSegment(String url, int index) {
        if (index < 0) {
            return null;
        }

        List<String> segments = extractSegments(url);
        if (segments == null || index >= segments.size()) {
            return null;
        }

        return segments.get(index);
    }

    public static String extractLastPathSegment(String url) {
        List<String> segments = extractSegments(url);
        if (segments == null || segments.isEmpty()) {
            return null;
        }

        return segments.get(segments.size() - 1);
    }

    private static List<String> extractSegments(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }

        String path = URI.create(url).getRawPath();
        if (path == null || path.isBlank() || "/".equals(path)) {
            return null;
        }

        List<String> segments = new ArrayList<>();
        StringBuilder currentSegment = new StringBuilder();
        boolean inSegment = false;

        for (int i = 0; i <= path.length(); i++) {
            char ch = i < path.length() ? path.charAt(i) : '/';

            if (ch == '/') {
                if (inSegment) {
                    segments.add(currentSegment.toString());
                    currentSegment.setLength(0);
                    inSegment = false;
                }
                continue;
            }

            if (!inSegment) {
                inSegment = true;
            }
            currentSegment.append(ch);
        }

        return segments.isEmpty() ? null : segments;
    }
}
