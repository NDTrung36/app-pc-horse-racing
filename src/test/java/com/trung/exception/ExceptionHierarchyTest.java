package com.trung.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExceptionHierarchyTest {

    @Test
    void hierarchy_ShouldUseExpectedSuperclassChain() {
        assertEquals(RuntimeException.class, CrawlerException.class.getSuperclass());
        assertEquals(CrawlerException.class, HtmlFetchException.class.getSuperclass());
        assertEquals(CrawlerException.class, ParseException.class.getSuperclass());
        assertEquals(CrawlerException.class, MappingException.class.getSuperclass());
        assertEquals(CrawlerException.class, BackendApiException.class.getSuperclass());
        assertEquals(CrawlerException.class, BackendUnavailableException.class.getSuperclass());
        assertEquals(ParseException.class, CalendarCrawlerException.class.getSuperclass());
        assertEquals(HtmlFetchException.class, SeleniumException.class.getSuperclass());
    }

    @Test
    void hierarchy_ShouldExposeContextFields() {
        RuntimeException cause = new RuntimeException("cause");
        BackendApiException ex = new BackendApiException(
                "backend failed",
                "https://example.com/api",
                "race",
                cause,
                503,
                "{\"error\":\"unavailable\"}"
        );

        assertEquals("backend failed", ex.getMessage());
        assertEquals("https://example.com/api", ex.getUrl());
        assertEquals("race", ex.getEntityType());
        assertEquals(cause, ex.getCause());
        assertEquals(503, ex.getStatusCode());
        assertEquals("{\"error\":\"unavailable\"}", ex.getResponseBody());
    }

    @Test
    void hierarchy_ShouldAllowNullContext() {
        MappingException ex = new MappingException("mapping failed");

        assertNull(ex.getUrl());
        assertNull(ex.getEntityType());
        assertNull(ex.getCause());
    }

    @Test
    void seleniumException_ShouldBeHtmlFetchException() {
        assertInstanceOf(HtmlFetchException.class, new SeleniumException("selenium failed"));
        assertTrue(HtmlFetchException.class.isAssignableFrom(SeleniumException.class));
    }

    @Test
    void calendarCrawlerException_ShouldBeParseException() {
        assertInstanceOf(ParseException.class, new CalendarCrawlerException("calendar failed"));
        assertTrue(ParseException.class.isAssignableFrom(CalendarCrawlerException.class));
    }
}
