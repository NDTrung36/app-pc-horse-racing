package com.trung.crawler.calendar;

import com.trung.model.RaceListInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalendarMapperTest {

    private CalendarMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CalendarMapper();
    }

    @Test
    void map_ValidNode_MapsToRaceListInfo() {
        CalendarLinkNode node = new CalendarLinkNode(
                "../race_list.html?kaisai_date=20240501&kaisai_id=202444050101",
                "Ohi"
        );

        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_date=20240501&kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("202444050101", info.getKaisaiId());
        assertEquals("Ohi", info.getRacetrackName());
    }

    @Test
    void map_RelativeUrlsResolution() {
        assertEquals("https://nar.netkeiba.com/top/race.html", mapper.resolveUrl("../top/race.html"));
        assertEquals("https://nar.netkeiba.com/race.html", mapper.resolveUrl("/race.html"));
        assertEquals("https://nar.netkeiba.com/race.html", mapper.resolveUrl("race.html"));
        assertEquals("http://example.com/race.html", mapper.resolveUrl("http://example.com/race.html"));
        assertEquals("https://example.com/race.html", mapper.resolveUrl("https://example.com/race.html"));
    }

    @Test
    void map_MissingDate_StillMaps() {
        CalendarLinkNode withoutDate = new CalendarLinkNode(
                "race_list.html?kaisai_id=202444050101",
                "Ohi"
        );
        assertNotNull(mapper.map(withoutDate));

        CalendarLinkNode missingId = new CalendarLinkNode(
                "race_list.html?kaisai_date=20240501",
                "Ohi"
        );
        assertNull(mapper.map(missingId));
    }
}
