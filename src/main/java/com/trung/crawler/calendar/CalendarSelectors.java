package com.trung.crawler.calendar;

public final class CalendarSelectors {
    private CalendarSelectors() {
        // Private constructor for static utility class
    }

    public static final String TABLE = "table.Calendar_Table";
    public static final String RACE_LINK = "table.Calendar_Table td.HaveData a[href*='race_list.html']";
    public static final String JYO_NAME = "span.JyoName";
}
