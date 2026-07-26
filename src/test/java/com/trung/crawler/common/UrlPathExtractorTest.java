package com.trung.crawler.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UrlPathExtractorTest {

    @Test
    void extractQueryParam_WhenParamExists_ReturnsValue() {
        String url = "https://example.com/race_list.html?kaisai_date=20240501&kaisai_id=202444050101";

        assertEquals("202444050101", UrlPathExtractor.extractQueryParam(url, "kaisai_id"));
    }

    @Test
    void extractQueryParam_WhenParamDoesNotExist_ReturnsNull() {
        String url = "https://example.com/race_list.html?kaisai_date=20240501&kaisai_id=202444050101";

        assertNull(UrlPathExtractor.extractQueryParam(url, "missing"));
    }

    @Test
    void extractPathSegment_WithValidUrlAndNoTrailingSlash_ReturnsSegment() {
        String url = "https://example.com/a/b/c";

        assertEquals("b", UrlPathExtractor.extractPathSegment(url, 1));
    }

    @Test
    void extractPathSegment_WithValidUrlAndTrailingSlash_ReturnsSegment() {
        String url = "https://example.com/a/b/c/";

        assertEquals("c", UrlPathExtractor.extractPathSegment(url, 2));
    }

    @Test
    void extractPathSegment_WhenIndexIsOutOfRange_ReturnsNull() {
        String url = "https://example.com/a/b/c";

        assertNull(UrlPathExtractor.extractPathSegment(url, 5));
    }

    @Test
    void extractPathSegment_WhenUrlHasTrailingSlashAndIndexOutOfRange_ReturnsNull() {
        String url = "https://example.com/a/b/c/";

        assertNull(UrlPathExtractor.extractPathSegment(url, 5));
    }

    @Test
    void extractQueryParam_WithNullOrBlankInputs_ReturnsNull() {
        String validUrl = "https://example.com/race_list.html?kaisai_id=202444050101";

        assertNull(UrlPathExtractor.extractQueryParam(null, "kaisai_id"));
        assertNull(UrlPathExtractor.extractQueryParam("", "kaisai_id"));
        assertNull(UrlPathExtractor.extractQueryParam("   ", "kaisai_id"));
        assertNull(UrlPathExtractor.extractQueryParam(validUrl, null));
        assertNull(UrlPathExtractor.extractQueryParam(validUrl, ""));
        assertNull(UrlPathExtractor.extractQueryParam(validUrl, "   "));
    }

    @Test
    void extractPathSegment_WithNegativeIndex_ReturnsNull() {
        String url = "https://example.com/a/b/c";

        assertNull(UrlPathExtractor.extractPathSegment(url, -1));
    }

    @Test
    void extractLastPathSegment_WithNoTrailingSlash_ReturnsLastSegment() {
        String url = "https://example.com/a/b/c";

        assertEquals("c", UrlPathExtractor.extractLastPathSegment(url));
    }

    @Test
    void extractLastPathSegment_WithTrailingSlash_ReturnsLastSegment() {
        String url = "https://example.com/a/b/c/";

        assertEquals("c", UrlPathExtractor.extractLastPathSegment(url));
    }

    @Test
    void extractLastPathSegment_WithOnlySlash_ReturnsNull() {
        assertNull(UrlPathExtractor.extractLastPathSegment("https://example.com/"));
        assertNull(UrlPathExtractor.extractLastPathSegment("/"));
    }

    @Test
    void extractLastPathSegment_WithNullOrBlankUrl_ReturnsNull() {
        assertNull(UrlPathExtractor.extractLastPathSegment(null));
        assertNull(UrlPathExtractor.extractLastPathSegment(""));
        assertNull(UrlPathExtractor.extractLastPathSegment("   "));
    }
}
