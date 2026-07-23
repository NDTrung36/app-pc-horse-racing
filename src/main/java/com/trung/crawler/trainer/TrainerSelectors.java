package com.trung.crawler.trainer;

public class TrainerSelectors {
    public static final String BODY = "body";
    public static final String NAME_CONTAINER = ".Name";
    public static final String NAME_TEXT = ".Name h1";
    public static final String TXT_01 = ".Name p.txt_01";
    public static final String PROFILE_TABLE = "#DetailTable, table.db_prof_table";
    public static final String CAREER_TABLE = "table.ResultsByYears";
    public static final String RACE_HISTORY_TABLE = "table.nk_tb_common.race_table_01";
    public static final String PAGINATION = ".common_pager";

    public static final String HORSE_LINK = "a[href*='/horse/']";
    public static final String JOCKEY_LINK = "a[href*='/jockey/']";
    public static final String RACE_LINK = "a[href*='/race/']";

    private TrainerSelectors() {
    }
}
