package com.trung.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RaceSummaryInfoTest {

    @Test
    void equalsAndHashCode_UseRaceIdAsIdentity() {
        RaceSummaryInfo first = new RaceSummaryInfo(
                "202630070101",
                "https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list",
                "1R",
                "Race A",
                "Race A",
                "14:15",
                "1000m",
                1000,
                "Dirt",
                "門別",
                "30",
                "Weather01",
                "ダ：稍"
        );
        RaceSummaryInfo second = new RaceSummaryInfo(
                "202630070101",
                "https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list",
                "1R",
                "Race B",
                "Race B",
                "14:30",
                "1200m",
                1200,
                "Dirt",
                "大井",
                "44",
                "Weather02",
                "ダ：良"
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertTrue(first.toString().contains("202630070101"));
    }
}
