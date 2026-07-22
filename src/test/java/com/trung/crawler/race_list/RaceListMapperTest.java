package com.trung.crawler.race_list;

import com.trung.model.RaceSummaryInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RaceListMapperTest {

    private RaceListMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new RaceListMapper();
    }

    @Test
    void map_ValidNode_MapsToRaceSummaryInfo() {
        RaceSummaryNode node = new RaceSummaryNode(
                "../race/result.html?race_id=202630070101&rf=race_list",
                "https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list",
                "202630070101",
                "1R",
                "北のハードワーカー...(2歳)",
                "北のハードワーカー...(2歳)",
                "14:15",
                "1000m",
                "Dart",
                "門別",
                "30",
                "Weather01",
                "ダ：稍"
        );

        RaceSummaryInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("202630070101", info.getRaceId());
        assertEquals("https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list", info.getRaceUrl());
        assertEquals("1R", info.getRaceNumber());
        assertEquals("北のハードワーカー...(2歳)", info.getRaceName());
        assertEquals("北のハードワーカー...(2歳)", info.getRawTitle());
        assertEquals("14:15", info.getStartTime());
        assertEquals("1000m", info.getDistanceText());
        assertEquals(1000, info.getDistanceMeters());
        assertEquals("Dirt", info.getSurfaceType());
        assertEquals("門別", info.getVenueName());
        assertEquals("30", info.getVenueCode());
        assertEquals("Weather01", info.getWeatherText());
        assertEquals("ダ：稍", info.getTrackConditionText());
    }

    @Test
    void map_IncompleteNode_ReturnsNull() {
        assertNull(mapper.map(null));

        RaceSummaryNode missingId = new RaceSummaryNode(
                "../race/result.html?race_id=202630070101&rf=race_list",
                "https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list",
                "",
                "1R",
                "Race",
                "Race",
                "14:15",
                "1000m",
                "Dart",
                "門別",
                "30",
                "Weather01",
                "ダ：稍"
        );

        assertNull(mapper.map(missingId));
    }

    @Test
    void map_InvalidDistanceText_ReturnsNullDistanceMeters() {
        RaceSummaryNode node = new RaceSummaryNode(
                "../race/result.html?race_id=202630070101&rf=race_list",
                "https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list",
                "202630070101",
                "1R",
                "Race",
                "Race",
                "14:15",
                "abc",
                "Shiba",
                "大井",
                "44",
                "Weather02",
                "芝：良"
        );

        RaceSummaryInfo info = mapper.map(node);

        assertNotNull(info);
        assertNull(info.getDistanceMeters());
        assertEquals("Turf", info.getSurfaceType());
    }
}
