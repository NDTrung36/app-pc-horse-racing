package com.trung.crawler.horse;

import com.trung.exception.HorseCrawlerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HorseParserTest {

    private HorseParser parser;

    @BeforeEach
    void setUp() {
        parser = new HorseParser();
    }

    @Test
    void parse_NullOrEmptyHtml_ThrowsException() {
        assertThrows(HorseCrawlerException.class, () -> parser.parse(null));
        assertThrows(HorseCrawlerException.class, () -> parser.parse(""));
        assertThrows(HorseCrawlerException.class, () -> parser.parse("   "));
    }

    @Test
    void parse_MaintenancePage_ThrowsException() {
        String html = "<html><body id='horse_detail'><div>ただいまメンテナンス中です</div></body></html>";
        assertThrows(HorseCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_WrongPageMissingBodyId_ThrowsException() {
        String html = "<html><body><div class='db_head'>Test</div></body></html>";
        assertThrows(HorseCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parse_CompleteHorseHtml_ParsesSuccessfully() {
        String html = createSampleHorseHtml(true, true, true);

        List<HorseNode> nodes = parser.parse(html);
        assertNotNull(nodes);
        assertEquals(1, nodes.size());

        HorseNode node = nodes.get(0);
        assertEquals("リュウノアキレス", node.getProfileNode().getHorseName());
        assertEquals("牡2歳　鹿毛", node.getProfileNode().getRawSexAgeColor());
        assertEquals("2024年2月17日", node.getProfileNode().getRawBirthday());
        assertEquals("川島雅人 (北海道)", node.getProfileNode().getRawTrainerText());
        assertEquals("/trainer/05723/", node.getProfileNode().getRawTrainerHref());
        assertEquals("蓑島竜一", node.getProfileNode().getRawOwnerText());
        assertEquals("/owner/099031/", node.getProfileNode().getRawOwnerHref());
        assertEquals("村上欽哉牧場", node.getProfileNode().getRawBreederText());
        assertEquals("/breeder/560208/", node.getProfileNode().getRawBreederHref());
        assertEquals("新冠町", node.getProfileNode().getRawOrigin());

        // Pedigree
        assertEquals("サンダースノー", node.getPedigreeNode().getSire());
        assertEquals("カウントオンミー", node.getPedigreeNode().getDam());
        assertEquals("Helmet", node.getPedigreeNode().getGrandsire());

        // Race history
        assertFalse(node.getRaceHistoryNodes().isEmpty());
        assertEquals("2026/07/21", node.getRaceHistoryNodes().get(0).getRawDate());
        assertEquals("2", node.getRaceHistoryNodes().get(0).getRawFinish());
    }

    @Test
    void parse_MissingTrainer_ParsesSuccessfully() {
        String html = createSampleHorseHtml(false, true, true);

        List<HorseNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertNull(nodes.get(0).getProfileNode().getRawTrainerHref());
    }

    @Test
    void parse_MissingOwner_ParsesSuccessfully() {
        String html = createSampleHorseHtml(true, false, true);

        List<HorseNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertNull(nodes.get(0).getProfileNode().getRawOwnerHref());
    }

    @Test
    void parse_MissingBreeder_ParsesSuccessfully() {
        String html = createSampleHorseHtml(true, true, false);

        List<HorseNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertNull(nodes.get(0).getProfileNode().getRawBreederHref());
    }

    @Test
    void parse_MissingEnglishName_ParsesSuccessfully() {
        String html = createSampleHorseHtml(true, true, true);

        List<HorseNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertEquals("リュウノアキレス", nodes.get(0).getProfileNode().getHorseName());
    }

    @Test
    void parse_NoRaceHistoryTable_ReturnsNodeWithEmptyHistory() {
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='db_head'><div class='horse_title'><h1>テスト馬</h1><p class='txt_01'>牡3歳 栗毛</p></div></div>" +
                "<table class='db_prof_table'><tbody><tr><th>生年月日</th><td>2023年3月10日</td></tr></tbody></table>" +
                "</body></html>";

        List<HorseNode> nodes = parser.parse(html);
        assertEquals(1, nodes.size());
        assertTrue(nodes.get(0).getRaceHistoryNodes().isEmpty());
    }

    private String createSampleHorseHtml(boolean includeTrainer, boolean includeOwner, boolean includeBreeder) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body id='horse_detail' class='db'>");
        sb.append("<div class='db_head'><div class='horse_title'>");
        sb.append("<h1>リュウノアキレス</h1>");
        sb.append("<p class='txt_01'>牡2歳　鹿毛</p>");
        sb.append("</div></div>");

        sb.append("<table class='db_prof_table'><tbody>");
        sb.append("<tr><th>生年月日</th><td>2024年2月17日</td></tr>");

        if (includeTrainer) {
            sb.append("<tr><th>調教師</th><td><a href='/trainer/05723/'>川島雅人</a> (北海道)</td></tr>");
        }
        if (includeOwner) {
            sb.append("<tr><th>馬主</th><td><a href='/owner/099031/'>蓑島竜一</a></td></tr>");
        }
        if (includeBreeder) {
            sb.append("<tr><th>生産者</th><td><a href='/breeder/560208/'>村上欽哉牧場</a></td></tr>");
        }

        sb.append("<tr><th>産地</th><td>新冠町</td></tr>");
        sb.append("<tr><th>セリ取引価格</th><td>440万円</td></tr>");
        sb.append("<tr><th>獲得賞金 (中央)</th><td>0万円</td></tr>");
        sb.append("<tr><th>獲得賞金 (地方)</th><td>120万円</td></tr>");
        sb.append("<tr><th>通算成績</th><td><a href='/horse/2024103830/'>3戦1勝</a></td></tr>");
        sb.append("</tbody></table>");

        sb.append("<span id='horse_pedigree_box'>");
        sb.append("<table class='blood_table'><tbody>");
        sb.append("<tr><td class='b_ml'>サンダースノー</td><td>Helmet</td></tr>");
        sb.append("<tr><td>Eastern Joy</td></tr>");
        sb.append("<tr><td class='b_fml'>カウントオンミー</td><td>バブルガムフェロー</td></tr>");
        sb.append("<tr><td>サンセットバレー</td></tr>");
        sb.append("</tbody></table></span>");

        sb.append("<div id='HorseInfo'><table class='db_h_race_results'>");
        sb.append("<thead><tr><th>日付</th><th>レース名</th><th>着順</th><th>騎手</th><th>距離</th><th>馬場</th><th>タイム</th></tr></thead>");
        sb.append("<tbody><tr>");
        sb.append("<td>2026/07/21</td>");
        sb.append("<td><a href='/race/202630072105/'>2歳未勝利</a></td>");
        sb.append("<td>2</td>");
        sb.append("<td><a href='/jockey/result/recent/a05df/'>阿部龍</a></td>");
        sb.append("<td>ダ1000</td>");
        sb.append("<td>良</td>");
        sb.append("<td>1:01.9</td>");
        sb.append("</tr></tbody></table></div>");

        sb.append("</body></html>");
        return sb.toString();
    }

    // BUG 1: horseId from setCurrentUrl when DOM has no 通算成績 link
    @Test
    void parse_HorseId_ResolvedFromSetCurrentUrl() {
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='horse_title'><h1>テスト馬</h1></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>生年月日</th><td>2022年3月10日</td></tr>" +
                "</tbody></table>" +
                "</body></html>";

        parser.setCurrentUrl("https://db.netkeiba.com/horse/2022102162/");
        List<HorseNode> nodes = parser.parse(html);

        assertEquals(1, nodes.size());
        assertEquals("2022102162", nodes.get(0).getProfileNode().getHorseId(),
                "HorseId must be extracted from setCurrentUrl when DOM link is absent");
    }

    // BUG 2: owner label with ideographic space (\u3000)
    @Test
    void parse_Owner_WithFullWidthSpace_ParsedCorrectly() {
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='horse_title'><h1>テスト馬</h1></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>\u99ac\u4e3b</th><td><a href='/owner/099031/'>蓑島竜一</a></td></tr>" +
                "</tbody></table>" +
                "</body></html>";

        List<HorseNode> nodes = parser.parse(html);

        assertEquals(1, nodes.size());
        assertEquals("蓑島竜一", nodes.get(0).getProfileNode().getRawOwnerText(),
                "Owner must be parsed even when th label contains ideographic/NBSP spaces");
        assertEquals("/owner/099031/", nodes.get(0).getProfileNode().getRawOwnerHref());
    }

    // BUG 3/4: Race History found without #HorseInfo wrapper
    @Test
    void parse_RaceHistory_FoundWithoutHorseInfoWrapper() {
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='horse_title'><h1>テスト馬</h1></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>生年月日</th><td>2024年1月1日</td></tr>" +
                "</tbody></table>" +
                "<table class='db_h_race_results'>" +
                "<thead><tr><th>日付</th><th>レース名</th><th>着順</th><th>騎手</th><th>距離</th><th>馬場</th><th>タイム</th></tr></thead>" +
                "<tbody><tr>" +
                "<td>2026/07/21</td>" +
                "<td><a href='/race/202630072105/'>2歳未勝利</a></td>" +
                "<td>1</td>" +
                "<td><a href='/jockey/result/recent/a05df/'>阿部龍</a></td>" +
                "<td>ダ1000</td><td>良</td><td>1:01.9</td>" +
                "</tr></tbody></table>" +
                "</body></html>";

        List<HorseNode> nodes = parser.parse(html);

        assertEquals(1, nodes.size());
        assertFalse(nodes.get(0).getRaceHistoryNodes().isEmpty(),
                "Race history must be parsed when table.db_h_race_results exists outside #HorseInfo");
        assertEquals("ダ1000", nodes.get(0).getRaceHistoryNodes().get(0).getRawDistance());
    }

    @Test
    void parse_SexAgeColor_OutsideHorseTitle_ParsedSuccessfully() {
        // p.txt_01 is a sibling of div.horse_title under div.db_head_name
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='db_head'><div class='db_head_name'>" +
                "<div class='horse_title'><h1>キタサンブラック</h1></div>" +
                "<p class='txt_01'>牡7歳 鹿毛</p>" +
                "</div></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>生年月日</th><td>2012年3月10日</td></tr>" +
                "</tbody></table>" +
                "</body></html>";

        List<HorseNode> nodes = parser.parse(html);

        assertEquals(1, nodes.size());
        assertEquals("キタサンブラック", nodes.get(0).getProfileNode().getHorseName());
        assertEquals("牡7歳 鹿毛", nodes.get(0).getProfileNode().getRawSexAgeColor());
    }
}
