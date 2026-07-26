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
    void map_AbsoluteAndRelativeUrls_PreservePreviousBehavior() {
        RaceListInfo absolute = mapper.map(new CalendarLinkNode(
                "https://example.com/race_list.html?kaisai_id=ABC123",
                "Tokyo"
        ));
        assertNotNull(absolute);
        assertEquals("https://example.com/race_list.html?kaisai_id=ABC123", absolute.getRaceListUrl());
        assertEquals("ABC123", absolute.getKaisaiId());
        assertEquals("Tokyo", absolute.getRacetrackName());

        RaceListInfo rootRelative = mapper.map(new CalendarLinkNode(
                "/race_list.html?kaisai_date=20240501&kaisai_id=202444050102",
                "Nakayama"
        ));
        assertNotNull(rootRelative);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_date=20240501&kaisai_id=202444050102", rootRelative.getRaceListUrl());
        assertEquals("202444050102", rootRelative.getKaisaiId());
        assertEquals("Nakayama", rootRelative.getRacetrackName());

        RaceListInfo noPrefix = mapper.map(new CalendarLinkNode(
                "race_list.html?kaisai_date=20240501&kaisai_id=202444050103",
                null
        ));
        assertNotNull(noPrefix);
        assertEquals("https://nar.netkeiba.com/race_list.html?kaisai_date=20240501&kaisai_id=202444050103", noPrefix.getRaceListUrl());
        assertEquals("202444050103", noPrefix.getKaisaiId());
        assertEquals("", noPrefix.getRacetrackName());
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
