package com.trung.crawler.race_list;

public final class RaceListSelectors {
    private RaceListSelectors() {
        // Utility class
    }

    public static final String RACE_LIST_BODY = "div.RaceList_Body.RaceList_Top";
    public static final String DATE_LIST = "#date_list";
    public static final String VENUE_BLOCK = "dl.RaceList_DataList";
    public static final String RACE_ITEM = "li.RaceList_DataItem";
    public static final String CANONICAL_RACE_LINK = "a[href*='race/result.html?race_id=']";
    public static final String ANY_RACE_LINK = "a[href*='race_id=']";
    public static final String RACE_LINK_CANDIDATES = "a[href*='race/result.html'], a[href*='race/shutuba.html'], a[href*='race/race.html'], a[href*='race_id='], [data-race-id]";
    public static final String RACE_NUMBER = ".Race_Num";
    public static final String RACE_TITLE = ".RaceList_ItemTitle > .ItemTitle";
    public static final String RACE_DATA = ".RaceData";
    public static final String START_TIME = ".RaceData > span:first-child";
    public static final String RACE_SURFACE = ".RaceData > span.Dart, .RaceData > span.Shiba, .RaceData > span.Jump";
    public static final String VENUE_TITLE = ".RaceList_DataTitle";
    public static final String VENUE_DESCRIPTION = ".RaceList_DataDesc";
    public static final String VENUE_CODE_LINK = ".RaceList_Haraimodoshi a[href*='racecourse_page.html?jyo_cd=']";
    public static final String WEATHER_ICON = ".Weather .Icon_Weather";
    public static final String DIRT_TRACK_CONDITION = ".Da";
    public static final String TURF_TRACK_CONDITION = ".Shiba";
}
