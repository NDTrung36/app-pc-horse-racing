package com.trung.crawler.calendar;

import com.trung.exception.CalendarCrawlerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalendarParserTest {

    private CalendarParser parser;

    @BeforeEach
    void setUp() {
        parser = new CalendarParser();
    }

    @Test
    void parse_NullOrEmptyHtml_ThrowsException() {
        assertThrows(CalendarCrawlerException.class, () -> parser.parse(null));
        assertThrows(CalendarCrawlerException.class, () -> parser.parse(""));
        assertThrows(CalendarCrawlerException.class, () -> parser.parse("   "));
    }

    @Test
    void parse_MaintenanceHtml_MissingTable_ThrowsException() {
        String html = loadFixture("calendar_missing_table.html");
        assertThrows(CalendarCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_EmptyCalendarTable_ReturnsEmptyList() {
        String html = loadFixture("calendar_empty_table.html");
        List<CalendarLinkNode> nodes = parser.parse(html);
        assertNotNull(nodes);
        assertTrue(nodes.isEmpty());
    }

    @Test
    void parse_ValidHtml_ExtractsLinkNodes() {
        String html = loadFixture("calendar_valid.html");

        List<CalendarLinkNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());

        CalendarLinkNode node = nodes.get(0);
        assertEquals("race_list.html?kaisai_date=20240501&kaisai_id=202444050101", node.getRawHref());
        assertEquals("Tokyo", node.getJyoName());
    }

    @Test
    void parse_InvalidHref_Skipped() {
        String html = loadFixture("calendar_invalid_href.html");

        List<CalendarLinkNode> nodes = parser.parse(html);
        assertTrue(nodes.isEmpty());
    }

    private String loadFixture(String fileName) {
        try (InputStream is = getClass().getResourceAsStream(fileName)) {
            if (is == null) {
                fail("Fixture file not found: " + fileName);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            fail("Failed to read fixture file: " + fileName + " - " + e.getMessage());
            return null;
        }
    }
}
