package com.trung.crawler.racelist;

import com.trung.exception.ParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RaceListParserTest {

    private RaceListParser parser;

    @BeforeEach
    void setUp() {
        parser = new RaceListParser();
    }

    @Test
    void parse_NullOrEmptyHtml_ThrowsException() {
        assertThrows(ParseException.class, () -> parser.parse(null));
        assertThrows(ParseException.class, () -> parser.parse(""));
        assertThrows(ParseException.class, () -> parser.parse("   "));
    }

    @Test
    void parse_MissingTable_ThrowsException() {
        String html = loadFixture("racelist_missing_table.html");
        assertThrows(ParseException.class, () -> parser.parse(html));
    }

    @Test
    void parse_EmptyTable_ReturnsEmptyList() {
        String html = loadFixture("racelist_empty_table.html");
        List<RaceLinkNode> nodes = parser.parse(html);
        assertNotNull(nodes);
        assertTrue(nodes.isEmpty());
    }

    @Test
    void parse_ValidHtml_ExtractsLinkNodes() {
        String html = loadFixture("racelist_valid.html");

        List<RaceLinkNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());

        RaceLinkNode node = nodes.get(0);
        assertEquals("result.html?race_id=202630070101", node.getRawHref());
        assertEquals("2yo Unraced", node.getRaceName());
    }

    @Test
    void parse_InvalidHref_Skipped() {
        String html = loadFixture("racelist_invalid_href.html");

        List<RaceLinkNode> nodes = parser.parse(html);
        assertTrue(nodes.isEmpty());
    }

    private String loadFixture(String fileName) {
        try (InputStream is = getClass().getResourceAsStream(fileName)) {
            if (is == null) {
                fail("Fixture file not found: " + fileName);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            fail("Failed to read fixture file: " + fileName + " - " + e.getMessage());
            return null;
        }
    }
}
