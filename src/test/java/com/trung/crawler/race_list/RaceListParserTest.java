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

        // Input kaisai_id=2026300701 -> 12 Race
        List<RaceSummaryNode> mombetsu = parser.parse(html, "2026300701");
        assertEquals(12, mombetsu.size());
        assertTrue(mombetsu.stream().allMatch(n -> n.getRaceId().startsWith("2026300701")));

        // Input kaisai_id=2026440701 -> 12 Race
        List<RaceSummaryNode> ohi = parser.parse(html, "2026440701");
        assertEquals(12, ohi.size());
        assertTrue(ohi.stream().allMatch(n -> n.getRaceId().startsWith("2026440701")));

        // Input kaisai_id=2026480701 -> 12 Race
        List<RaceSummaryNode> funabashi = parser.parse(html, "2026480701");
        assertEquals(12, funabashi.size());
        assertTrue(funabashi.stream().allMatch(n -> n.getRaceId().startsWith("2026480701")));

        // Input kaisai_id=2026500701 -> 12 Race
        List<RaceSummaryNode> sonoda = parser.parse(html, "2026500701");
        assertEquals(12, sonoda.size());
        assertTrue(sonoda.stream().allMatch(n -> n.getRaceId().startsWith("2026500701")));
    }

    @Test
    void parse_ValidHtml_ExtractsRaceNodesForTargetVenue() {
        String html = raceListHtml(
                "<dl class='RaceList_DataList' style='display : block'>" +
                        "<dt class='RaceList_DataHeader'>" +
                        "<div class='RaceList_Haraimodoshi'>" +
                        "<a class='LinkMore' href='../racecourse/racecourse_page.html?jyo_cd=30&rf=race_list'>Mombetsu TOP</a>" +
                        "</div>" +
                        "<p class='RaceList_DataTitle RaceList_DataTitleLink'><small>6回</small>門別<small>5日目</small><small class='icon-nighter'></small></p>" +
                        "<div class='RaceList_DataDesc'>" +
                        "<span class='Weather'>天気：<span class='Icon_Weather Weather01'></span></span>" +
                        "<span class='Shiba'>芝：−</span>" +
                        "<span class='Da'>ダ：稍</span>" +
                        "</div>" +
                        "</dt>" +
                        "<dd class='RaceList_Data'>" +
                        "<ul>" +
                        raceItem("202630070101", "../race/result.html?race_id=202630070101&rf=race_list", "../race/movie.html?race_id=202630070101&rf=race_list",
                                "1R", "北のハードワーカー...(2歳)", "14:15", "Dart", "ダ1000m", true, true) +
                        "</ul>" +
                        "</dd>" +
                        "</dl>",
                "<dl class='RaceList_DataList' style='display : none'>" +
                        "<dt class='RaceList_DataHeader'>" +
                        "<div class='RaceList_Haraimodoshi'>" +
                        "<a class='LinkMore' href='../racecourse/racecourse_page.html?jyo_cd=44&rf=race_list'>Ohi TOP</a>" +
                        "</div>" +
                        "<p class='RaceList_DataTitle RaceList_DataTitleLink'><small>5回</small>大井<small>3日目</small></p>" +
                        "<div class='RaceList_DataDesc'>" +
                        "<span class='Weather'>天気：<span class='Icon_Weather Weather02'></span></span>" +
                        "<span class='Shiba'>芝：良</span>" +
                        "<span class='Da'>ダ：稍</span>" +
                        "</div>" +
                        "</dt>" +
                        "<dd class='RaceList_Data'>" +
                        "<ul>" +
                        raceItem("202644070201", "../race/result.html?race_id=202644070201&rf=race_list", "../race/movie.html?race_id=202644070201&rf=race_list",
                                "2R", "3歳七八", "14:35", "Shiba", "芝1600m", false, false) +
                        "</ul>" +
                        "</dd>" +
                        "</dl>");

        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");

        assertEquals(1, nodes.size());

        RaceSummaryNode first = nodes.get(0);
        assertEquals("../race/result.html?race_id=202630070101&rf=race_list", first.getRawHref());
        assertEquals("https://nar.netkeiba.com/race/result.html?race_id=202630070101&rf=race_list", first.getRaceUrl());
        assertEquals("202630070101", first.getRaceId());
        assertEquals("1R", first.getRaceNumber());
        assertEquals("北のハードワーカー...(2歳)", first.getRaceName());
        assertEquals("14:15", first.getStartTime());
        assertEquals("1000m", first.getDistanceText());
        assertEquals("Dart", first.getSurfaceText());
        assertEquals("門別", first.getVenueName());
        assertEquals("30", first.getVenueCode());
    }

    @Test
    void parse_InvalidRaceIdAndMissingRaceId_AreSkipped() {
        String html = raceListHtml(
                "<dl class='RaceList_DataList' style='display : block'>" +
                        "<dt class='RaceList_DataHeader'>" +
                        "<div class='RaceList_Haraimodoshi'>" +
                        "<a class='LinkMore' href='../racecourse/racecourse_page.html?jyo_cd=30&rf=race_list'>Mombetsu TOP</a>" +
                        "</div>" +
                        "<p class='RaceList_DataTitle RaceList_DataTitleLink'><small>6回</small>門別<small>5日目</small></p>" +
                        "<div class='RaceList_DataDesc'>" +
                        "<span class='Weather'>天気：<span class='Icon_Weather Weather01'></span></span>" +
                        "<span class='Shiba'>芝：−</span>" +
                        "<span class='Da'>ダ：稍</span>" +
                        "</div>" +
                        "</dt>" +
                        "<dd class='RaceList_Data'>" +
                        "<ul>" +
                        raceItem("invalid", "../race/result.html?race_id=invalid&rf=race_list", "../race/movie.html?race_id=invalid&rf=race_list",
                                "1R", "Invalid", "14:15", "Dart", "ダ1000m", false, false) +
                        raceItem("202630070103", "../race/result.html?race_id=202630070103&rf=race_list", "../race/movie.html?race_id=202630070103&rf=race_list",
                                "3R", "Valid", "15:15", "Dart", "ダ1200m", false, false) +
                        "</ul>" +
                        "</dd>" +
                        "</dl>");

        List<RaceSummaryNode> nodes = parser.parse(html, "2026300701");

        assertEquals(1, nodes.size());
        assertEquals("202630070103", nodes.get(0).getRaceId());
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
        sb.append("<div class='RaceList_Haraimodoshi'>");
        sb.append("<a class='LinkMore' href='../racecourse/racecourse_page.html?jyo_cd=").append(jyoCd).append("&rf=race_list'>").append(venueName).append(" TOP</a>");
        sb.append("</div>");
        sb.append("<p class='RaceList_DataTitle RaceList_DataTitleLink'>").append(venueName).append("</p>");
        sb.append("<div class='RaceList_DataDesc'><span class='Weather'>天気：<span class='Icon_Weather Weather01'></span></span></div>");
        sb.append("</dt>");
        sb.append("<dd class='RaceList_Data'><ul>");
        for (int r = 1; r <= 12; r++) {
            String raceId = String.format("%s%02d", kaisaiId, r);
            sb.append(raceItem(raceId, "../race/result.html?race_id=" + raceId + "&rf=race_list",
                    "../race/movie.html?race_id=" + raceId + "&rf=race_list",
                    r + "R", "Race " + r, "14:00", "Dart", "ダ1200m", false, false));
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

    private String raceItem(String raceId, String resultHref, String movieHref, String raceNumber, String raceName,
                            String startTime, String surfaceClass, String distanceText, boolean includeNote,
                            boolean includeMyHorse) {
        StringBuilder builder = new StringBuilder();
        builder.append("<li class='RaceList_DataItem'>");
        builder.append("<a href='").append(resultHref).append("' class=''>");
        builder.append("<div class='Race_Num Race_Fixed'><span>");
        builder.append("<span class='MyRace_List_Item' id='myrace_").append(raceId).append("' style='display: none;'></span>");
        builder.append(raceNumber);
        builder.append("</span></div>");
        builder.append("<div class='RaceList_ItemContent'>");
        builder.append("<div class='RaceList_ItemTitle'><span class='ItemTitle'>").append(raceName).append("</span></div>");
        builder.append("<div class='RaceData'>");
        builder.append("<span>").append(startTime).append("</span>");
        builder.append("<span class='").append(surfaceClass).append("'>").append(distanceText).append("</span>");
        builder.append("12頭");
        if (includeNote) {
            builder.append("<img id='note_").append(raceId).append("' class='disp_none' src='note.png' alt='' width='13'/>");
        }
        if (includeMyHorse) {
            builder.append("<img id='myhorse_").append(raceId).append("' class='disp_none' src='myhorse.png' alt='' width='15'/>");
        }
        builder.append("<img class='Icon_Ipat' src='ipat.png' alt='' width='36'/>");
        builder.append("</div>");
        builder.append("</div>");
        builder.append("</a>");
        builder.append("<a href='").append(movieHref).append("' class='LinkIconRaceMovie' id='movie_").append(raceId).append("'>");
        builder.append("<img src='movie.png'/>");
        builder.append("</a>");
        builder.append("</li>");
        return builder.toString();
    }
}
