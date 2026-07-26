package com.trung.crawler.racelist;

import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.ParseException;
import com.trung.model.RaceInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RaceListCrawlerTest {

    @Test
    void crawlByKaisaiId_ValidHtml_ExtractsAndDeduplicatesRaces() {
        String html = "<html><body><div class='RaceList_Data'>" +
                "<a href='result.html?race_id=202630070101'><span class='RaceName'>Race 1</span></a>" +
                "<a href='result.html?race_id=202630070102'><span class='RaceName'>Race 2</span></a>" +
                "<a href='result.html?race_id=202630070101'><span class='RaceName'>Race 1 Duplicate</span></a>" +
                "</div></body></html>";

        HtmlProvider htmlProvider = url -> html;
        RaceListCrawler crawler = new RaceListCrawler(htmlProvider, new RaceListUrlBuilder(), new RaceListParser());

        List<RaceInfo> races = crawler.crawlByKaisaiId("2026300701");

        assertNotNull(races);
        assertEquals(2, races.size());
        assertEquals("202630070101", races.get(0).getRaceId());
        assertEquals("202630070102", races.get(1).getRaceId());
    }

    @Test
    void crawlByKaisaiId_EmptyHtml_ReturnsEmptyList() {
        String html = "<html><body><div class='RaceList_Data'></div></body></html>";
        HtmlProvider htmlProvider = url -> html;
        RaceListCrawler crawler = new RaceListCrawler(htmlProvider, new RaceListUrlBuilder(), new RaceListParser());

        List<RaceInfo> races = crawler.crawlByKaisaiId("2026300701");
        assertNotNull(races);
        assertTrue(races.isEmpty());
    }

    @Test
    void crawlByKaisaiId_MissingContainer_ThrowsParseException() {
        String html = "<html><body><div class='error'>Maintenance</div></body></html>";
        HtmlProvider htmlProvider = url -> html;
        RaceListCrawler crawler = new RaceListCrawler(htmlProvider, new RaceListUrlBuilder(), new RaceListParser());

        assertThrows(ParseException.class, () -> crawler.crawlByKaisaiId("2026300701"));
    }

    @Test
    void crawlByKaisaiId_NodesWithMissingRaceId_FiltersNullMappedResults() {
        String html = "<html><body><div class='RaceList_Data'>" +
                "<a href='result.html?other_param=123'><span class='RaceName'>No Race ID</span></a>" +
                "<a href='result.html?race_id=202630070101'><span class='RaceName'>Valid Race</span></a>" +
                "</div></body></html>";

        HtmlProvider htmlProvider = url -> html;
        RaceListCrawler crawler = new RaceListCrawler(htmlProvider, new RaceListUrlBuilder(), new RaceListParser());

        List<RaceInfo> races = crawler.crawlByKaisaiId("2026300701");

        assertNotNull(races);
        assertEquals(1, races.size());
        assertEquals("202630070101", races.get(0).getRaceId());
    }
}
