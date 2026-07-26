package com.trung.crawler.racelist;

import com.trung.exception.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RaceListUrlBuilderTest {

    private RaceListUrlBuilder urlBuilder;

    @BeforeEach
    void setUp() {
        urlBuilder = new RaceListUrlBuilder();
    }

    @Test
    void buildUrl_ValidKaisaiId_ReturnsCorrectUrl() {
        String url = urlBuilder.buildUrl("2026300701");
        assertEquals("https://nar.netkeiba.com/top/race_list.html?kaisai_id=2026300701", url);
    }

    @Test
    void buildUrl_NullOrBlankKaisaiId_ThrowsException() {
        assertThrows(ParseException.class, () -> urlBuilder.buildUrl(null));
        assertThrows(ParseException.class, () -> urlBuilder.buildUrl(""));
        assertThrows(ParseException.class, () -> urlBuilder.buildUrl("   "));
    }
}
