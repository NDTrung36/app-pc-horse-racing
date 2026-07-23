package com.trung.crawler.trainer;

import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.TrainerCrawlerException;
import com.trung.model.TrainerInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrainerCrawlerTest {

    private TrainerParser parser;
    private TrainerMapper mapper;

    @BeforeEach
    void setUp() {
        parser = new TrainerParser();
        mapper = new TrainerMapper();
    }

    @Test
    void crawlTrainer_NullOrBlankInput_ThrowsException() {
        HtmlProvider htmlProvider = targetUrl -> createSampleTrainerProfileHtml();
        TrainerCrawler crawler = new TrainerCrawler(htmlProvider, parser, mapper);

        assertThrows(TrainerCrawlerException.class, () -> crawler.crawlTrainer(null));
        assertThrows(TrainerCrawlerException.class, () -> crawler.crawlTrainer(""));
        assertThrows(TrainerCrawlerException.class, () -> crawler.crawlTrainer("   "));
    }

    @Test
    void crawlTrainer_ValidTrainerId_CrawlsSuccessfully() {
        String trainerId = "05723";
        HtmlProvider htmlProvider = targetUrl -> {
            if (targetUrl.contains("race.html")) {
                return createSampleTrainerHistoryHtml();
            }
            return createSampleTrainerProfileHtml();
        };

        TrainerCrawler crawler = new TrainerCrawler(htmlProvider, parser, mapper);
        TrainerInfo info = crawler.crawlTrainer(trainerId);

        assertNotNull(info);
        assertNotNull(info.getProfile());
        assertEquals("05723", info.getProfile().getTrainerId());
        assertEquals("川島雅人", info.getProfile().getKanjiName());
        assertEquals("カワシママサト", info.getProfile().getKatakanaName());
        assertFalse(info.getRaceHistories().isEmpty());
    }

    @Test
    void crawlTrainer_TrainerUrlInput_ExtractsIdAndCrawlsSuccessfully() {
        String url = "https://db.netkeiba.com/trainer/05723/";
        HtmlProvider htmlProvider = targetUrl -> {
            if (targetUrl.contains("race.html")) {
                return createSampleTrainerHistoryHtml();
            }
            return createSampleTrainerProfileHtml();
        };

        TrainerCrawler crawler = new TrainerCrawler(htmlProvider, parser, mapper);
        TrainerInfo info = crawler.crawlTrainer(url);

        assertNotNull(info);
        assertEquals("05723", info.getProfile().getTrainerId());
    }

    @Test
    void crawlTrainer_MissingHistory_CrawlsProfileWithoutFailing() {
        String trainerId = "05723";
        HtmlProvider htmlProvider = targetUrl -> {
            if (targetUrl.contains("race.html")) {
                return "<html><body><div>No history</div></body></html>";
            }
            return createSampleTrainerProfileHtml();
        };

        TrainerCrawler crawler = new TrainerCrawler(htmlProvider, parser, mapper);
        TrainerInfo info = crawler.crawlTrainer(trainerId);

        assertNotNull(info);
        assertEquals("05723", info.getProfile().getTrainerId());
        assertTrue(info.getRaceHistories().isEmpty(), "Race history should be empty when missing, but not fail the crawl");
    }

    @Test
    void crawlTrainer_MaintenancePage_ThrowsException() {
        String trainerId = "05723";
        HtmlProvider htmlProvider = targetUrl -> "<html><body>ただいまメンテナンス中です</body></html>";

        TrainerCrawler crawler = new TrainerCrawler(htmlProvider, parser, mapper);

        assertThrows(TrainerCrawlerException.class, () -> crawler.crawlTrainer(trainerId));
    }

    @Test
    void crawlTrainer_WrongPage_ThrowsException() {
        String trainerId = "05723";
        HtmlProvider htmlProvider = targetUrl -> "<html><body><div>Wrong page</div></body></html>";

        TrainerCrawler crawler = new TrainerCrawler(htmlProvider, parser, mapper);

        assertThrows(TrainerCrawlerException.class, () -> crawler.crawlTrainer(trainerId));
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
