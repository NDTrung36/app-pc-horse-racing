package com.trung.crawler.race;

import com.trung.exception.RaceCrawlerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RaceParserTest {

    private RaceParser parser;

    @BeforeEach
    void setUp() {
        parser = new RaceParser();
    }

    @Test
    void parse_NullOrEmptyHtml_ThrowsException() {
        assertThrows(RaceCrawlerException.class, () -> parser.parse(null));
        assertThrows(RaceCrawlerException.class, () -> parser.parse(""));
        assertThrows(RaceCrawlerException.class, () -> parser.parse("   "));
    }

    @Test
    void parse_MaintenancePage_ThrowsException() {
        String html = "<html><body><div>ただいまメンテナンス中です</div></body></html>";
        assertThrows(RaceCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_MalformedHtml_ThrowsException() {
        String html = "<html><body><div><<invalid html tag structure without header box or table";
        assertThrows(RaceCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_MissingResultTableAndNotCancelled_ThrowsException() {
        String html = "<html><body><div class='RaceList_NameBox'><div class='RaceName'>Test</div></div></body></html>";
        assertThrows(RaceCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_CompleteHeaderAndResultTable_ParsesSuccessfully() {
        String html = createSampleRaceHtml("1R", "北のハードワーカー菊地広人賞(2歳)", "14:15発走 / ダ1000m(右) / 天候:晴",
                "6回 門別 5日目 サラ系２歳 2歳 12頭 本賞金:50.0、14.0、10.5、7.0、3.5万円", true, true);

        List<RaceNode> nodes = parser.parse(html);
        assertNotNull(nodes);
        assertEquals(1, nodes.size());

        RaceNode node = nodes.get(0);
        assertEquals("1R", node.getRawRaceNumber());
        assertEquals("北のハードワーカー菊地広人賞(2歳)", node.getRawRaceName());
        assertEquals("14:15", node.getRawStartTime());
        assertEquals("ダ1000m", node.getRawDistanceSurface());
        assertEquals("右", node.getRawDirection());
        assertEquals("晴", node.getRawWeatherText());
        assertTrue(node.getRawTrackCondition().contains("良"));
        assertFalse(node.getRawResultRows().isEmpty());
    }

    @Test
    void parse_MissingRaceName_ParsesWithoutThrowing() {
        String html = createSampleRaceHtml("2R", null, "14:35発走 / 芝1200m(左) / 天候:曇",
                "5回 大井 3日目 10頭 本賞金:30.0万円", true, true);

        List<RaceNode> nodes = parser.parse(html);
        assertNotNull(nodes);
        assertEquals(1, nodes.size());
        assertEquals("2R", nodes.get(0).getRawRaceNumber());
        assertNull(nodes.get(0).getRawRaceName());
    }

    @Test
    void parse_MissingWeather_ParsesSuccessfully() {
        String html = createSampleRaceHtml("3R", "No Weather Race", "15:00発走 / ダ1600m(右)",
                "1回 園田 1日目 8頭 本賞金:40.0万円", false, true);

        List<RaceNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertNull(nodes.get(0).getRawWeatherText());
        assertNull(nodes.get(0).getRawWeatherIconClass());
    }

    @Test
    void parse_MissingPrize_ParsesSuccessfully() {
        String html = createSampleRaceHtml("4R", "No Prize Race", "15:30発走 / 芝2000m(右) / 天候:雨",
                "2回 船橋 2日目 14頭", true, true);

        List<RaceNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertNull(nodes.get(0).getRawPrize());
    }

    @Test
    void parse_CancelledRace_ParsesStatusAndRows() {
        String html = "<html><body>" +
                "<div class='RaceList_NameBox'>" +
                "<div class='Race_Num Race_Fixed'><span class='RaceNum'>5R</span></div>" +
                "<div class='RaceName'>Cancelled Race</div>" +
                "<div class='RaceData01'>16:00発走 / ダ1000m / 天候:晴</div>" +
                "</div>" +
                "<table id='All_Result_Table'>" +
                "<tbody>" +
                "<tr><td class='Result_Num'><div class='Rank'>取</div></td><td class='Horse_Info'><span class='Horse_Name'><a href='/horse/1/'>Horse 1</a></span></td></tr>" +
                "</tbody>" +
                "</table>" +
                "</body></html>";

        List<RaceNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertEquals("取", nodes.get(0).getRawResultRows().get(0).getRawFinishPosition());
    }

    @Test
    void parse_AbandonedRace_ParsesStatus() {
        String html = "<html><body>" +
                "<div class='RaceList_NameBox'>" +
                "<div class='Race_Num Race_Fixed'><span class='RaceNum'>6R</span></div>" +
                "<div class='RaceName'>Abandoned Race</div>" +
                "<div class='RaceData01'>16:30発走 レース中止</div>" +
                "</div>" +
                "</body></html>";

        List<RaceNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertEquals("6R", nodes.get(0).getRawRaceNumber());
    }

    @Test
    void parse_MissingTrackCondition_ParsesWithoutError() {
        String html = createSampleRaceHtml("7R", "No Track Condition", "17:00発走 / ダ1400m(右) / 天候:晴",
                "1回 川崎 1日目 10頭", true, false);

        List<RaceNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertNull(nodes.get(0).getRawTrackCondition());
    }

    private String createSampleRaceHtml(String raceNum, String raceName, String raceData01, String raceData02, boolean includeWeatherIcon, boolean includeTrackCondition) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body>");
        sb.append("<div class='RaceNumWrap'>");
        sb.append("<div class='RaceList_NameBox'>");
        sb.append("<div class='RaceList_Item01'><div class='Race_Num Race_Fixed'><span class='RaceNum'>").append(raceNum).append("</span></div></div>");
        sb.append("<div class='RaceList_Item02'>");
        if (raceName != null) {
            sb.append("<div class='RaceName'>").append(raceName).append("</div>");
        }
        sb.append("<div class='RaceData01'>").append(raceData01);
        if (includeWeatherIcon) {
            sb.append(" <span class='Icon_Weather Weather01'></span>");
        }
        if (includeTrackCondition) {
            sb.append(" <span class='Item04'>/ 馬場:良</span>");
        }
        sb.append("</div>");
        sb.append("<div class='RaceData02'><span>").append(raceData02).append("</span></div>");
        sb.append("</div>");
        sb.append("</div>");
        sb.append("</div>");
        sb.append("<table id='All_Result_Table' class='RaceTable01'>");
        sb.append("<tbody>");
        sb.append("<tr>");
        sb.append("<td class='Result_Num'><div class='Rank'>1</div></td>");
        sb.append("<td class='Num'>1</td><td class='Num'>1</td>");
        sb.append("<td class='Horse_Info'><span class='Horse_Name'><a href='https://db.netkeiba.com/horse/2024103830/'>Test Horse</a></span><div class='Horse_Info_Detail'><span class='Detail_Left'>牡2</span></div></td>");
        sb.append("<td class='Jockey_Info'><span class='JockeyWeight'>54.0</span></td>");
        sb.append("<td class='Jockey'><a href='https://db.netkeiba.com/jockey/a05df/'>Jockey A</a></td>");
        sb.append("<td class='Time'><span class='RaceTime'>1:02.4</span></td>");
        sb.append("<td class='Odds'><span class='OddsPeople'>1</span><span class='Odds_Ninki'>1.5</span></td>");
        sb.append("<td class='Time'>37.9</td>");
        sb.append("<td class='Trainer'><span class='LabelGray'>北海道</span><a href='https://db.netkeiba.com/trainer/05723/'>Trainer A</a></td>");
        sb.append("<td class='Weight'>496(0)</td>");
        sb.append("</tr>");
        sb.append("</tbody>");
        sb.append("</table>");
        sb.append("</body></html>");
        return sb.toString();
    }
}
