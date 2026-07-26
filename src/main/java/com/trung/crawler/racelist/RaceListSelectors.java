package com.trung.crawler.racelist;

public final class RaceListSelectors {
    private RaceListSelectors() {}

    public static final String TABLE = "div.RaceList_Data";
    public static final String RACE_LINK = "a[href*='race_id']";
    public static final String RACE_NAME = "span.RaceName";
}
