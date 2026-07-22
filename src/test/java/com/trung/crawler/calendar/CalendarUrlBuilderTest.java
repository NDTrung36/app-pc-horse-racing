package com.trung.crawler.calendar;

import com.trung.exception.CalendarCrawlerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalendarUrlBuilderTest {

    private CalendarUrlBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new CalendarUrlBuilder();
    }

    @Test
    void buildUrl_ValidYearAndMonth_ReturnsCorrectUrl() {
        String url = builder.buildUrl(2024, 5);
        assertEquals("https://nar.netkeiba.com/top/calendar.html?year=2024&month=5", url);
    }

    @Test
    void buildUrl_InvalidYear_ThrowsException() {
        CalendarCrawlerException ex1 = assertThrows(CalendarCrawlerException.class, () -> builder.buildUrl(0, 5));
        assertTrue(ex1.getMessage().contains("Year must be positive"));

        CalendarCrawlerException ex2 = assertThrows(CalendarCrawlerException.class, () -> builder.buildUrl(-2024, 5));
        assertTrue(ex2.getMessage().contains("Year must be positive"));
    }

    @Test
    void buildUrl_InvalidMonth_ThrowsException() {
        CalendarCrawlerException ex1 = assertThrows(CalendarCrawlerException.class, () -> builder.buildUrl(2024, 0));
        assertTrue(ex1.getMessage().contains("Month must be between 1 and 12"));

        CalendarCrawlerException ex2 = assertThrows(CalendarCrawlerException.class, () -> builder.buildUrl(2024, 13));
        assertTrue(ex2.getMessage().contains("Month must be between 1 and 12"));
    }
}
