package com.trung.crawler.calendar;

import com.trung.exception.CalendarCrawlerException;

public class CalendarUrlBuilder {
    private static final String BASE_URL = "https://nar.netkeiba.com/top/calendar.html";

    public String buildUrl(int year, int month) {
        if (year < 1900 || year > 2100) {
            throw new CalendarCrawlerException("Invalid year: " + year);
        }
        if (month < 1 || month > 12) {
            throw new CalendarCrawlerException("Invalid month: " + month);
        }
        return BASE_URL + "?year=" + year + "&month=" + month;
    }
}
