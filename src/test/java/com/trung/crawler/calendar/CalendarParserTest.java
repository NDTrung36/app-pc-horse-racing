package com.trung.crawler.calendar;

import com.trung.exception.CalendarCrawlerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        String html = "<html><body><div class='error'>Site Maintenance</div></body></html>";
        assertThrows(CalendarCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_EmptyCalendarTable_ReturnsEmptyList() {
        String html = "<html><body><table class='Calendar_Table'><tr><td>No data</td></tr></table></body></html>";
        List<CalendarLinkNode> nodes = parser.parse(html);
        assertNotNull(nodes);
        assertTrue(nodes.isEmpty());
    }

    @Test
    void parse_ValidHtml_ExtractsLinkNodes() {
        String html = "<html><body>" +
                "<table class='Calendar_Table'>" +
                "<tr>" +
                "<td class='HaveData'>" +
                "<a href='race_list.html?kaisai_date=20240501&kaisai_id=202444050101'>" +
                "<span class='JyoName'>Tokyo</span>" +
                "</a>" +
                "</td>" +
                "</tr>" +
                "</table>" +
                "</body></html>";

        List<CalendarLinkNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());

        CalendarLinkNode node = nodes.get(0);
        assertEquals("race_list.html?kaisai_date=20240501&kaisai_id=202444050101", node.getRawHref());
        assertEquals("Tokyo", node.getJyoName());
    }

    @Test
    void parse_InvalidHref_Skipped() {
        String html = "<html><body>" +
                "<table class='Calendar_Table'>" +
                "<tr>" +
                "<td class='HaveData'>" +
                "<a href=''>" +
                "<span class='JyoName'>Tokyo</span>" +
                "</a>" +
                "</td>" +
                "</tr>" +
                "</table>" +
                "</body></html>";

        List<CalendarLinkNode> nodes = parser.parse(html);
        assertTrue(nodes.isEmpty());
    }
}
