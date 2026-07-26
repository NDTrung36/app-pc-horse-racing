package com.trung.crawler.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UrlResolverTest {

    @Test
    void resolve_AbsoluteUrl_ReturnsSameUrl() {
        String result = UrlResolver.resolve(
                "https://example.com/a/b/c/page.html",
                "https://other.example.org/race_list.html"
        );

        assertEquals("https://other.example.org/race_list.html", result);
    }

    @Test
    void resolve_RelativeUrl_ReturnsResolvedUrl() {
        String result = UrlResolver.resolve(
                "https://example.com/a/b/c/page.html",
                "race_list.html"
        );

        assertEquals("https://example.com/a/b/c/race_list.html", result);
    }

    @Test
    void resolve_ParentDirectoryPath_ReturnsResolvedUrl() {
        String result = UrlResolver.resolve(
                "https://example.com/a/b/c/page.html",
                "../race_list.html"
        );

        assertEquals("https://example.com/a/b/race_list.html", result);
    }

    @Test
    void resolve_CurrentDirectoryPath_ReturnsResolvedUrl() {
        String result = UrlResolver.resolve(
                "https://example.com/a/b/c/page.html",
                "./race_list.html"
        );

        assertEquals("https://example.com/a/b/c/race_list.html", result);
    }

    @Test
    void resolve_RootPath_ReturnsResolvedUrl() {
        String result = UrlResolver.resolve(
                "https://example.com/a/b/c/page.html",
                "/race_list.html"
        );

        assertEquals("https://example.com/race_list.html", result);
    }

    @Test
    void resolve_MultipleParentDirectories_ReturnsResolvedUrl() {
        String result = UrlResolver.resolve(
                "https://example.com/a/b/c/d/page.html",
                "../../../race_list.html"
        );

        assertEquals("https://example.com/a/race_list.html", result);
    }

    @Test
    void resolve_NoPrefix_ReturnsResolvedUrl() {
        String result = UrlResolver.resolve(
                "https://example.com/a/b/c/page.html",
                "race_list.html?kaisai_date=20240501"
        );

        assertEquals("https://example.com/a/b/c/race_list.html?kaisai_date=20240501", result);
    }

    @Test
    void resolve_NullRawHref_ReturnsNull() {
        assertNull(UrlResolver.resolve("https://example.com/a/b/c/page.html", null));
    }

    @Test
    void resolve_BlankRawHref_ReturnsNull() {
        assertNull(UrlResolver.resolve("https://example.com/a/b/c/page.html", "   "));
    }
}
