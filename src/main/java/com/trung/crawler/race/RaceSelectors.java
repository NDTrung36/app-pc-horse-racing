package com.trung.crawler.race;

public final class RaceSelectors {
    private RaceSelectors() {
    }

    public static final String RESULT_TABLE_ID = "All_Result_Table";
    public static final String RESULT_TABLE = "table#All_Result_Table";
    public static final String RACE_HEADER_BOX = "div.RaceList_NameBox";
    public static final String RACE_NUMBER = "div.Race_Num.Race_Fixed span.RaceNum";
    public static final String RACE_NAME = "div.RaceName";
    public static final String RACE_DATA_01 = "div.RaceData01";
    public static final String RACE_DATA_02 = "div.RaceData02";
    public static final String TRACK_CONDITION = "div.RaceData01 span.Item04";
    public static final String WEATHER_ICON = "div.RaceData01 span[class*='Icon_Weather']";
    public static final String RESULT_ROWS = "table#All_Result_Table tbody tr";
    public static final String REFUND_TABLE = "table.Payout_Detail_Table";
    public static final String CORNER_TABLE = "table.RaceCommon_Table.Corner_Num";
}
