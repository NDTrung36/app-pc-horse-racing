package com.trung.crawler.horse;

public class HorseSelectors {
    public static final String BODY = "body#horse_detail";
    public static final String PROFILE_TABLE = "table.db_prof_table";
    public static final String HORSE_TITLE = ".horse_title";
    public static final String HORSE_INFO = "#HorseInfo";
    public static final String PEDIGREE = "#horse_pedigree_box";
    public static final String TRAINER_LINK = "a[href*='/trainer/']";
    public static final String OWNER_LINK = "a[href*='/owner/']";
    public static final String BREEDER_LINK = "a[href*='/breeder/']";
    public static final String RACE_HISTORY_TABLE = "#HorseInfo table.db_h_race_results";
    public static final String PEDIGREE_TABLE = "#horse_pedigree_box table.blood_table";

    private HorseSelectors() {
    }
}
