package com.trung.crawler.race_list;

import com.trung.exception.RaceListCrawlerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RaceListParserTest {

    private RaceListParser parser;

    @BeforeEach
    void setUp() {
        parser = new RaceListParser();
    }

    @Test
    void parse_NullOrEmptyHtml_ReturnsEmptyList() {
        assertTrue(parser.parse(null).isEmpty());
        assertTrue(parser.parse("").isEmpty());
        assertTrue(parser.parse("   ").isEmpty());
    }

    @Test
    void parse_MaintenanceHtml_MissingBody_ThrowsException() {
        String html = "<html><body><div class='error'>Maintenance</div></body></html>";
        assertThrows(RaceListCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_EmptyRaceList_ReturnsEmptyList() {
        String html = "<html><body>" +
                "<div class='RaceList_Body RaceList_Top'>" +
                "<div class='RaceList_Box'></div>" +
                "</div>" +
                "</body></html>";

        List<RaceSummaryNode> nodes = parser.parse(html);
        assertNotNull(nodes);
        assertTrue(nodes.isEmpty());
    }

    @Test
    void parse_MultiVenueHtml_ScopesToTargetKaisaiId() {
        String html = createFourVenueHtml(); // 4 venues * 12 races = 48 races total in HTML

        List<RaceSummaryNode> mombetsu = parser.parse(html, "2026300701");
        assertEquals(12, mombetsu.size());
        assertTrue(mombetsu.stream().allMatch(n -> n.getRaceId().startsWith("2026300701")));

        List<RaceSummaryNode> ohi = parser.parse(html, "2026440701");
        assertEquals(12, ohi.size());
        assertTrue(ohi.stream().allMatch(n -> n.getRaceId().startsWith("2026440701")));
    }

    @Test
    void parse_ResultHtmlLink_ParsesSuccessfully() {
        String html = createSingleRaceVenueHtml("../race/result.html?race_id=202630070101&rf=race_list", "202630070101", "1R", "Result Race");
        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(1, nodes.size());
        assertEquals("202630070101", nodes.get(0).getRaceId());
        assertEquals("https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list", nodes.get(0).getRaceUrl());
    }

    @Test
    void parse_RaceHtmlLink_ParsesSuccessfully() {
        String html = createSingleRaceVenueHtml("../race/race.html?race_id=202630070102&rf=race_list", "202630070102", "2R", "Race Overview");
        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(1, nodes.size());
        assertEquals("202630070102", nodes.get(0).getRaceId());
        assertEquals("https://nar.netkeiba.com/race/race.html?race_id=202630070102&rf=race_list", nodes.get(0).getRaceUrl());
    }

    @Test
    void parse_ShutubaHtmlLink_ParsesSuccessfully() {
        String html = createSingleRaceVenueHtml("../race/shutuba.html?race_id=202630070103&rf=race_list", "202630070103", "3R", "Upcoming Shutuba");
        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(1, nodes.size());
        assertEquals("202630070103", nodes.get(0).getRaceId());
        assertEquals("https://nar.netkeiba.com/race/shutuba.html?race_id=202630070103&rf=race_list", nodes.get(0).getRaceUrl());
    }

    @Test
    void parse_MissingCanonicalFallback_ExtractsRaceNode() {
        String html = raceListHtml(
                "<dl class='RaceList_DataList' style='display : block'>" +
                        "<dt class='RaceList_DataHeader'><p class='RaceList_DataTitle'>門別</p></dt>" +
                        "<dd class='RaceList_Data'><ul>" +
                        "<li class='RaceList_DataItem'><a href='../custom/page.html?race_id=202630070104'><div class='Race_Num'><span>4R</span></div><div class='RaceList_ItemTitle'><span class='ItemTitle'>Fallback</span></div></a></li>" +
                        "</ul></dd></dl>");

        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(1, nodes.size());
        assertEquals("202630070104", nodes.get(0).getRaceId());
    }

    @Test
    void parse_CancelledRace_ParsesSuccessfully() {
        String html = createSingleRaceVenueHtml("../race/result.html?race_id=202630070105&rf=race_list", "202630070105", "5R", "Cancelled Race (取消)");
        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(1, nodes.size());
        assertEquals("202630070105", nodes.get(0).getRaceId());
    }

    @Test
    void parse_LiveRace_ParsesSuccessfully() {
        String html = createSingleRaceVenueHtml("../race/race.html?race_id=202630070106&rf=race_list", "202630070106", "6R", "Live Race");
        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(1, nodes.size());
        assertEquals("202630070106", nodes.get(0).getRaceId());
    }

    @Test
    void parse_FutureRace_ParsesSuccessfully() {
        String html = createSingleRaceVenueHtml("../race/shutuba.html?race_id=202630070107&rf=race_list", "202630070107", "7R", "Future Race");
        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(1, nodes.size());
        assertEquals("202630070107", nodes.get(0).getRaceId());
    }

    @Test
    void parse_MixedPage_ExtractsAllRaceTypes() {
        String html = raceListHtml(
                "<dl class='RaceList_DataList' style='display : block'>" +
                        "<dt class='RaceList_DataHeader'><p class='RaceList_DataTitle'>門別</p></dt>" +
                        "<dd class='RaceList_Data'><ul>" +
                        raceItem("202630070101", "../race/result.html?race_id=202630070101", "1R", "Result") +
                        raceItem("202630070102", "../race/race.html?race_id=202630070102", "2R", "Race") +
                        raceItem("202630070103", "../race/shutuba.html?race_id=202630070103", "3R", "Shutuba") +
                        raceItem("202630070104", "../race/result.html?race_id=202630070104", "4R", "Cancelled") +
                        "</ul></dd></dl>");

        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");
        assertEquals(4, nodes.size());
        assertEquals("202630070101", nodes.get(0).getRaceId());
        assertEquals("202630070102", nodes.get(1).getRaceId());
        assertEquals("202630070103", nodes.get(2).getRaceId());
        assertEquals("202630070104", nodes.get(3).getRaceId());
    }

    private String createSingleRaceVenueHtml(String href, String raceId, String raceNum, String raceName) {
        return raceListHtml(
                "<dl class='RaceList_DataList' style='display : block'>" +
                        "<dt class='RaceList_DataHeader'><p class='RaceList_DataTitle'>門別</p></dt>" +
                        "<dd class='RaceList_Data'><ul>" +
                        raceItem(raceId, href, raceNum, raceName) +
                        "</ul></dd></dl>");
    }

    private String createFourVenueHtml() {
        return raceListHtml(
                venueBlock("2026300701", "30", "門別", "display: block"),
                venueBlock("2026440701", "44", "大井", "display: none"),
                venueBlock("2026480701", "48", "船橋", "display: none"),
                venueBlock("2026500701", "50", "園田", "display: none")
        );
    }

    private String venueBlock(String kaisaiId, String jyoCd, String venueName, String style) {
        StringBuilder sb = new StringBuilder();
        sb.append("<dl class='RaceList_DataList' style='").append(style).append("'>");
        sb.append("<dt class='RaceList_DataHeader'>");
        sb.append("<p class='RaceList_DataTitle'>").append(venueName).append("</p>");
        sb.append("</dt>");
        sb.append("<dd class='RaceList_Data'><ul>");
        for (int r = 1; r <= 12; r++) {
            String raceId = String.format("%s%02d", kaisaiId, r);
            sb.append(raceItem(raceId, "../race/result.html?race_id=" + raceId + "&rf=race_list", r + "R", "Race " + r));
        }
        sb.append("</ul></dd></dl>");
        return sb.toString();
    }

    private String raceListHtml(String... venueBlocks) {
        StringBuilder builder = new StringBuilder();
        builder.append("<html><body>");
        builder.append("<div class='RaceList_Body RaceList_Top'>");
        builder.append("<div class='RaceList_Box'>");
        for (String venueBlock : venueBlocks) {
            builder.append(venueBlock);
        }
        builder.append("</div>");
        builder.append("</div>");
        builder.append("</body></html>");
        return builder.toString();
    }

    private String raceItem(String raceId, String resultHref, String raceNumber, String raceName) {
        StringBuilder builder = new StringBuilder();
        builder.append("<li class='RaceList_DataItem'>");
        builder.append("<a href='").append(resultHref).append("'>");
        builder.append("<div class='Race_Num Race_Fixed'><span>").append(raceNumber).append("</span></div>");
        builder.append("<div class='RaceList_ItemContent'>");
        builder.append("<div class='RaceList_ItemTitle'><span class='ItemTitle'>").append(raceName).append("</span></div>");
        builder.append("<div class='RaceData'><span>14:15</span><span class='Dart'>ダ1000m</span>12頭</div>");
        builder.append("</div>");
        builder.append("</a>");
        builder.append("</li>");
        return builder.toString();
    }
}
