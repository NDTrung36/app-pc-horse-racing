package com.trung.crawler.calendar;

import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.CalendarCrawlerException;
import com.trung.model.RaceListInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalendarCrawlerTest {

    private CalendarUrlBuilder urlBuilder;
    private CalendarParser parser;
    private CalendarMapper mapper;

    @BeforeEach
    void setUp() {
        urlBuilder = new CalendarUrlBuilder();
        parser = new CalendarParser();
        mapper = new CalendarMapper();
    }

    @Test
    void crawl_ValidHtmlWithDuplicates_ReturnsDeduplicatedList() {
        String html = "<html><body>" +
                "<table class='Calendar_Table'>" +
                "<tr>" +
                "<td class='HaveData'>" +
                "<a href='race_list.html?kaisai_date=20240501&kaisai_id=202444050101'><span class='JyoName'>Ohi</span></a>" +
                "<a href='race_list.html?kaisai_date=20240501&kaisai_id=202444050101'><span class='JyoName'>Ohi</span></a>" +
                "<a href='race_list.html?kaisai_date=20240502&kaisai_id=202444050201'><span class='JyoName'>Funabashi</span></a>" +
                "</td>" +
                "</tr>" +
                "</table>" +
                "</body></html>";

        HtmlProvider stubHtmlProvider = requestedUrl -> html;

        CalendarCrawler crawler = new CalendarCrawler(stubHtmlProvider, urlBuilder, parser, mapper);

        List<RaceListInfo> result = crawler.crawl(2024, 5);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_date=20240501&kaisai_id=202444050101", result.get(0).getRaceListUrl());
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_date=20240502&kaisai_id=202444050201", result.get(1).getRaceListUrl());
    }

    @Test
    void crawl_EmptyCalendar_ReturnsEmptyList() {
        String html = "<html><body><table class='Calendar_Table'></table></body></html>";
        HtmlProvider stubHtmlProvider = requestedUrl -> html;

        CalendarCrawler crawler = new CalendarCrawler(stubHtmlProvider, urlBuilder, parser, mapper);
        List<RaceListInfo> result = crawler.crawl(2024, 5);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void crawl_MissingCalendarTable_ThrowsException() {
        String html = "<html><body><div class='error'>Maintenance</div></body></html>";
        HtmlProvider stubHtmlProvider = requestedUrl -> html;

        CalendarCrawler crawler = new CalendarCrawler(stubHtmlProvider, urlBuilder, parser, mapper);

        assertThrows(CalendarCrawlerException.class, () -> crawler.crawl(2024, 5));
    }
}
