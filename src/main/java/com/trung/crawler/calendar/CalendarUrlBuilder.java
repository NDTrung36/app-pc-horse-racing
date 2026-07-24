package com.trung.crawler.calendar;

import com.trung.exception.CalendarCrawlerException;

public final class CalendarUrlBuilder {
    private static final String BASE_URL = "https://nar.netkeiba.com/top/calendar.html";

    public String buildUrl(int year, int month) {
        if (year <= 0) {
            throw new CalendarCrawlerException("Invalid year parameter: " + year + ". Year must be positive.");
        }
        if (month < 1 || month > 12) {
            throw new CalendarCrawlerException("Invalid month parameter: " + month + ". Month must be between 1 and 12.");
        }
        return BASE_URL + "?year=" + year + "&month=" + month;
    }
}
