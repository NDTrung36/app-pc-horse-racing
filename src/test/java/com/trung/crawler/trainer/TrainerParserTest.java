package com.trung.crawler.trainer;

import com.trung.exception.TrainerCrawlerException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrainerParserTest {

    private TrainerParser parser;

    @BeforeEach
    void setUp() {
        parser = new TrainerParser();
    }

    @Test
    void parseProfile_ValidProfileHtml_ParsesCorrectly() {
        String html = createSampleTrainerProfileHtml();
        Document doc = Jsoup.parse(html);

        TrainerProfileNode node = parser.parseProfile(doc);

        assertNotNull(node);
        assertEquals("川島雅人（カワシママサト）", node.getRawNameText());
        assertEquals("川島雅人", node.getRawKanjiName());
        assertEquals("カワシママサト", node.getRawKatakanaName());
        assertEquals("1973/02/25", node.getRawBirthday());
        assertEquals("地方", node.getRawRegion());
        assertEquals("茨城県", node.getRawBirthplace());
        assertEquals("2001年", node.getRawDebutYear());
        assertEquals("123勝", node.getRawCareerWins());
        assertEquals("5勝", node.getRawThisYearWins());
        assertEquals("1000万円", node.getRawCareerEarnings());
        assertEquals("/race/2001010101/", node.getRawFirstWinRaceHref());
        assertEquals("/horse/2000100001/", node.getRawFirstWinHorseHref());
    }

    @Test
    void parseProfile_YahagiFormatName_ParsesKanjiAndKatakanaCorrectly() {
        String html = "<html><body class='db'>" +
                "<div class='db_head'><div class='db_head_name'><div class='Name'>" +
                "<h1>矢作芳人（ヤハギヨシト）</h1>" +
                "<p class='txt_01'>1961/03/20 栗東</p>" +
                "</div></div></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>出身地</th><td>東京都</td></tr>" +
                "</tbody></table></body></html>";

        Document doc = Jsoup.parse(html);
        TrainerProfileNode node = parser.parseProfile(doc);

        assertNotNull(node);
        assertEquals("矢作芳人", node.getRawKanjiName());
        assertEquals("ヤハギヨシト", node.getRawKatakanaName());
        assertEquals("1961/03/20", node.getRawBirthday());
        assertEquals("栗東", node.getRawRegion());
    }

    @Test
    void parseHistory_ValidHistoryHtml_ParsesHeaderDriven() {
        String html = createSampleTrainerHistoryHtml();
        Document doc = Jsoup.parse(html);

        List<TrainerRaceHistoryNode> history = parser.parseHistory(doc);

        assertNotNull(history);
        assertEquals(1, history.size());

        TrainerRaceHistoryNode node = history.get(0);
        assertEquals("2026/07/21", node.getRawDate());
        assertEquals("盛岡3", node.getRawVenue());
        assertEquals("2歳未勝利", node.getRawRaceName());
        assertEquals("/race/202630072105/", node.getRawRaceHref());
        assertEquals("10", node.getRawRunnerCount());
        assertEquals("2", node.getRawFinish());
        assertEquals("リュウノアキレス", node.getRawHorseName());
        assertEquals("/horse/2024103830/", node.getRawHorseHref());
        assertEquals("阿部龍", node.getRawJockeyName());
        assertEquals("/jockey/result/recent/a05df/", node.getRawJockeyHref());
        assertEquals("ダ1000", node.getRawDistance());
        assertEquals("良", node.getRawTrackCondition());
        assertEquals("1:01.9", node.getRawTime());
    }

    @Test
    void parse_MaintenancePage_ThrowsException() {
        String html = "<html><body>ただいまメンテナンス中です</body></html>";

        assertThrows(TrainerCrawlerException.class, () -> parser.parse(html));
    }

    @Test
    void parseProfile_WrongPage_ThrowsException() {
        String html = "<html><body><div>Wrong page</div></body></html>";
        Document doc = Jsoup.parse(html);

        assertThrows(TrainerCrawlerException.class, () -> parser.parseProfile(doc));
    }

    @Test
    void parseHistory_MissingHistoryTable_ReturnsEmptyList() {
        String html = "<html><body><div id='contents'>No history</div></body></html>";
        Document doc = Jsoup.parse(html);

        List<TrainerRaceHistoryNode> history = parser.parseHistory(doc);
        assertNotNull(history);
        assertTrue(history.isEmpty());
    }

    @Test
    void parseHistory_WithoutTheadOrTbody_ParsesHeaderAndRowsCorrectly() {
        String html = "<html><body class='db'>" +
                "<table class='nk_tb_common race_table_01'>" +
                "<tr>" +
                "<th>日付</th><th>開催</th><th>天気</th><th>R</th><th>レース名</th>" +
                "<th>頭数</th><th>枠番</th><th>馬番</th><th>単勝</th><th>人気</th>" +
                "<th>着順</th><th>馬名</th><th>騎手</th><th>斤量</th><th>距離</th>" +
                "<th>馬場</th><th>タイム</th><th>着差</th><th>通過</th><th>上り</th>" +
                "<th>馬体重</th><th>勝ち馬</th><th>賞金(万円)</th>" +
                "</tr>" +
                "<tr>" +
                "<td>2026/07/22</td>" +
                "<td><a href='/race/202630072209/'>浦和</a></td>" +
                "<td>晴</td><td>9</td>" +
                "<td><a href='/race/202630072209/'>特選</a></td>" +
                "<td>9</td><td>4</td><td>4</td><td>9.7</td><td>5</td>" +
                "<td>5</td>" +
                "<td><a href='/horse/2022109056/'>マツリダ</a></td>" +
                "<td><a href='/jockey/result/recent/a05aa/'>矢野貴</a></td>" +
                "<td>54</td><td>ダ1200</td><td>良</td><td>1:14.6</td>" +
                "<td>0.9</td><td>8-8</td><td>37.2</td><td>462(-2)</td>" +
                "<td><a href='/horse/2020102779/'>トモエ</a></td><td>4.5</td>" +
                "</tr>" +
                "</table></body></html>";
        Document doc = Jsoup.parse(html);

        List<TrainerRaceHistoryNode> history = parser.parseHistory(doc);
        assertNotNull(history);
        assertEquals(1, history.size());
        TrainerRaceHistoryNode node = history.get(0);
        assertEquals("2026/07/22", node.getRawDate());
        assertEquals("マツリダ", node.getRawHorseName());
        assertEquals("5", node.getRawFinish());
        assertEquals("特選", node.getRawRaceName());
    }

    private String createSampleTrainerProfileHtml() {
        return "<html><body class='db'>" +
                "<div class='db_head'><div class='db_head_name'><div class='Name'>" +
                "<h1>川島雅人（カワシママサト）</h1>" +
                "<p class='txt_01'>1973/02/25 地方</p>" +
                "</div></div></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>出身地</th><td>茨城県</td></tr>" +
                "<tr><th>デビュー年</th><td>2001年</td></tr>" +
                "<tr><th>通算勝利数</th><td>123勝</td></tr>" +
                "<tr><th>本年勝利数</th><td>5勝</td></tr>" +
                "<tr><th>通算獲得賞金</th><td>1000万円</td></tr>" +
                "<tr><th>初勝利</th><td><a href='/race/2001010101/'>初勝利レース</a> (<a href='/horse/2000100001/'>初勝利馬</a>)</td></tr>" +
                "</tbody></table>" +
                "</body></html>";
    }

    private String createSampleTrainerHistoryHtml() {
        return "<html><body class='db'>" +
                "<table class='nk_tb_common race_table_01'>" +
                "<thead><tr>" +
                "<th>日付</th><th>開催</th><th>天気</th><th>R</th><th>レース名</th>" +
                "<th>頭数</th><th>枠番</th><th>馬番</th><th>単勝</th><th>人気</th>" +
                "<th>着順</th><th>馬名</th><th>騎手</th><th>斤量</th><th>距離</th>" +
                "<th>馬場</th><th>タイム</th><th>着差</th><th>通過</th><th>上り</th>" +
                "<th>馬体重</th><th>勝ち馬</th><th>賞金(万円)</th>" +
                "</tr></thead>" +
                "<tbody><tr>" +
                "<td>2026/07/21</td>" +
                "<td><a href='/race/202630072105/'>盛岡3</a></td>" +
                "<td>曇</td><td>5</td>" +
                "<td><a href='/race/202630072105/'>2歳未勝利</a></td>" +
                "<td>10</td><td>4</td><td>8</td><td>3.5</td><td>2</td>" +
                "<td>2</td>" +
                "<td><a href='/horse/2024103830/'>リュウノアキレス</a></td>" +
                "<td><a href='/jockey/result/recent/a05df/'>阿部龍</a></td>" +
                "<td>55</td><td>ダ1000</td><td>良</td><td>1:01.9</td>" +
                "<td>0.1</td><td>5-5</td><td>37.2</td><td>468(+2)</td>" +
                "<td><a href='/horse/2024100002/'>ヴィーナスフロスト</a></td><td>0</td>" +
                "</tr></tbody>" +
                "</table></body></html>";
    }
}
