package com.trung.crawler.racelist;

import com.trung.model.RaceInfo;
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
    void map_NullNode_ReturnsNull() {
        RaceInfo info = mapper.map(null);
        assertNull(info);
    }

    @Test
    void map_BlankHref_ReturnsNull() {
        assertNull(mapper.map(new RaceLinkNode(null, "2yo Unraced")));
        assertNull(mapper.map(new RaceLinkNode("", "2yo Unraced")));
        assertNull(mapper.map(new RaceLinkNode("   ", "2yo Unraced")));
    }

    @Test
    void map_MissingRaceId_ReturnsNull() {
        RaceLinkNode node = new RaceLinkNode("result.html?kaisai_date=20260701", "2yo Unraced");
        RaceInfo info = mapper.map(node);
        assertNull(info);
    }

    @Test
    void map_AbsoluteUrl_ResolvesCorrectly() {
        RaceLinkNode node = new RaceLinkNode(
                "https://example.com/result.html?race_id=202630070101",
                "Tokyo Feature"
        );
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://example.com/result.html?race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
        assertEquals("Tokyo Feature", info.getRaceName());
    }

    @Test
    void map_RelativeUrl_ResolvesAgainstBaseUrl() {
        RaceLinkNode node = new RaceLinkNode("result.html?race_id=202630070101", "2yo Unraced");
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/result.html?race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
    }

    @Test
    void map_ParentDirectoryHref_ResolvesCorrectly() {
        RaceLinkNode node = new RaceLinkNode("../result.html?race_id=202630070101", "2yo Unraced");
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/result.html?race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
    }

    @Test
    void map_CurrentDirectoryHref_ResolvesCorrectly() {
        RaceLinkNode node = new RaceLinkNode("./result.html?race_id=202630070101", "2yo Unraced");
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/result.html?race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
    }

    @Test
    void map_RootRelativeHref_ResolvesCorrectly() {
        RaceLinkNode node = new RaceLinkNode("/result.html?race_id=202630070101", "2yo Unraced");
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/result.html?race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
    }

    @Test
    void map_MultipleParentDirectoriesHref_ResolvesCorrectly() {
        RaceLinkNode node = new RaceLinkNode("../../result.html?race_id=202630070101", "2yo Unraced");
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/result.html?race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
    }

    @Test
    void map_NoPrefixHref_ResolvesCorrectly() {
        RaceLinkNode node = new RaceLinkNode("race/result.html?race_id=202630070101", "2yo Unraced");
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/race/result.html?race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
    }

    @Test
    void map_NullRaceName_DefaultsToEmptyString() {
        RaceLinkNode node = new RaceLinkNode("result.html?race_id=202630070101", null);
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("", info.getRaceName());
    }

    @Test
    void map_ValidMapping_PopulatesAllFields() {
        RaceLinkNode node = new RaceLinkNode(
                "result.html?kaisai_date=20260701&race_id=202630070101",
                "2yo Unraced"
        );
        RaceInfo info = mapper.map(node);

        assertNotNull(info);
        assertEquals("https://nar.netkeiba.com/result.html?kaisai_date=20260701&race_id=202630070101", info.getRaceUrl());
        assertEquals("202630070101", info.getRaceId());
        assertEquals("2yo Unraced", info.getRaceName());
    }
}
