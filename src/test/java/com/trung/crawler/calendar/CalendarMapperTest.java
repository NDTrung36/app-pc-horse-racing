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
                "Ohi",
                "Ohi \u2606 \uFF17", // Night race star and Graded race G
                "Ohi"
        );

        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_date=20240501&kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("20240501", info.getKaisaiDate());
        assertEquals("202444050101", info.getKaisaiId());
        assertEquals("Ohi", info.getRacetrackName());
        assertEquals("44", info.getRacetrackCode());
        assertTrue(info.isNightRace());
        assertTrue(info.isGradedRace());
    }

    @Test
    void map_UnicodeRaceTypeDetection_NightRaceOnly() {
        CalendarLinkNode node = new CalendarLinkNode(
                "race_list.html?kaisai_date=20240501&kaisai_id=202444050101",
                "Kochi",
                "Kochi \u2606", // Night race symbol \u2606
                "Kochi"
        );

        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertTrue(info.isNightRace());
        assertFalse(info.isGradedRace());
    }

    @Test
    void map_UnicodeRaceTypeDetection_GradedRaceOnly() {
        CalendarLinkNode node = new CalendarLinkNode(
                "race_list.html?kaisai_date=20240501&kaisai_id=202444050101",
                "Mombetsu",
                "Mombetsu \uFF17", // Graded race symbol \uFF17
                "Mombetsu"
        );

        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertFalse(info.isNightRace());
        assertTrue(info.isGradedRace());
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
    void map_MissingQueryParams_ReturnsNull() {
        CalendarLinkNode missingDate = new CalendarLinkNode(
                "race_list.html?kaisai_id=202444050101",
                "Ohi", "", ""
        );
        assertNull(mapper.map(missingDate));

        CalendarLinkNode missingId = new CalendarLinkNode(
                "race_list.html?kaisai_date=20240501",
                "Ohi", "", ""
        );
        assertNull(mapper.map(missingId));
    }
}
