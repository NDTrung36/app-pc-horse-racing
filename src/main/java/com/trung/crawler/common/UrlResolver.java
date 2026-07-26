package com.trung.crawler.common;

import java.net.URISyntaxException;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.Deque;

public final class UrlResolver {

    private UrlResolver() {
    }

    public static String resolve(String baseUrl, String rawHref) {
        if (rawHref == null || rawHref.isBlank()) {
            return null;
        }

        URI resolved = URI.create(baseUrl).resolve(rawHref);
        String normalizedPath = normalizePath(resolved.getPath());

        try {
            return new URI(
                    resolved.getScheme(),
                    resolved.getAuthority(),
                    normalizedPath,
                    resolved.getQuery(),
                    resolved.getFragment()
            ).toString();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Failed to rebuild resolved URI", e);
        }
    }

    private static String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }

        boolean absolute = path.charAt(0) == '/';
        boolean trailingSlash = path.length() > 1 && path.charAt(path.length() - 1) == '/';
        Deque<String> segments = new ArrayDeque<>();
        StringBuilder currentSegment = new StringBuilder();

        for (int i = 0; i <= path.length(); i++) {
            char ch = i < path.length() ? path.charAt(i) : '/';

            if (ch == '/') {
                String segment = currentSegment.toString();
                if (segment.isEmpty() || ".".equals(segment)) {
                    // Skip empty and current-directory segments.
                } else if ("..".equals(segment)) {
                    if (!segments.isEmpty() && !"..".equals(segments.peekLast())) {
                        segments.removeLast();
                    } else if (!absolute) {
                        segments.addLast(segment);
                    }
                } else {
                    segments.addLast(segment);
                }
                currentSegment.setLength(0);
                continue;
            }

            currentSegment.append(ch);
        }

        StringBuilder normalized = new StringBuilder();
        if (absolute) {
            normalized.append('/');
        }

        boolean first = true;
        for (String segment : segments) {
            if (!first) {
                normalized.append('/');
            }
            normalized.append(segment);
            first = false;
        }

        if (trailingSlash && normalized.length() > 0 && normalized.charAt(normalized.length() - 1) != '/') {
            normalized.append('/');
        }

        if (normalized.length() == 0) {
            return absolute ? "/" : "";
        }

        return normalized.toString();
    }
}
