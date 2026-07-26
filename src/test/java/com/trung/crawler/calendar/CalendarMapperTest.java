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
    void map_NullNode_ReturnsNull() {
        RaceListInfo info = mapper.map(null);
        assertNull(info);
    }

    @Test
    void map_BlankHref_ReturnsNull() {
        assertNull(mapper.map(new CalendarLinkNode(null, "Ohi")));
        assertNull(mapper.map(new CalendarLinkNode("", "Ohi")));
        assertNull(mapper.map(new CalendarLinkNode("   ", "Ohi")));
    }

    @Test
    void map_MissingKaisaiId_ReturnsNull() {
        CalendarLinkNode node = new CalendarLinkNode("race_list.html?kaisai_date=20240501", "Ohi");
        RaceListInfo info = mapper.map(node);
        assertNull(info);
    }

    @Test
    void map_AbsoluteUrl_ResolvesCorrectly() {
        CalendarLinkNode node = new CalendarLinkNode(
                "https://example.com/race_list.html?kaisai_id=ABC123",
                "Tokyo"
        );
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://example.com/race_list.html?kaisai_id=ABC123", info.getRaceListUrl());
        assertEquals("ABC123", info.getKaisaiId());
        assertEquals("Tokyo", info.getRacetrackName());
    }

    @Test
    void map_RelativeUrl_ResolvesAgainstBaseUrl() {
        CalendarLinkNode node = new CalendarLinkNode("race_list.html?kaisai_id=202444050101", "Ohi");
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("202444050101", info.getKaisaiId());
    }

    @Test
    void map_ParentDirectoryHref_ResolvesCorrectly() {
        CalendarLinkNode node = new CalendarLinkNode("../race_list.html?kaisai_id=202444050101", "Ohi");
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("202444050101", info.getKaisaiId());
    }

    @Test
    void map_CurrentDirectoryHref_ResolvesCorrectly() {
        CalendarLinkNode node = new CalendarLinkNode("./race_list.html?kaisai_id=202444050101", "Ohi");
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("202444050101", info.getKaisaiId());
    }

    @Test
    void map_RootRelativeHref_ResolvesCorrectly() {
        CalendarLinkNode node = new CalendarLinkNode("/race_list.html?kaisai_id=202444050101", "Ohi");
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("202444050101", info.getKaisaiId());
    }

    @Test
    void map_MultipleParentDirectoriesHref_ResolvesCorrectly() {
        CalendarLinkNode node = new CalendarLinkNode("../../race_list.html?kaisai_id=202444050101", "Ohi");
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("202444050101", info.getKaisaiId());
    }

    @Test
    void map_NoPrefixHref_ResolvesCorrectly() {
        CalendarLinkNode node = new CalendarLinkNode("top/race_list.html?kaisai_id=202444050101", "Ohi");
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/top/race_list.html?kaisai_id=202444050101", info.getRaceListUrl());
        assertEquals("202444050101", info.getKaisaiId());
    }

    @Test
    void map_NullRacetrackName_DefaultsToEmptyString() {
        CalendarLinkNode node = new CalendarLinkNode("race_list.html?kaisai_id=202444050101", null);
        RaceListInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("", info.getRacetrackName());
    }

    @Test
    void map_ValidMapping_PopulatesAllFields() {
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
}
