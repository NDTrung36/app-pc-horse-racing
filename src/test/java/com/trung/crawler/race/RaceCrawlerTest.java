package com.trung.crawler.race;

import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.RaceCrawlerException;
import com.trung.model.RaceInfo;
import com.trung.model.RaceSummaryInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RaceCrawlerTest {

    private RaceParser parser;
    private RaceMapper mapper;

    @BeforeEach
    void setUp() {
        parser = new RaceParser();
        mapper = new RaceMapper();
    }

    @Test
    void crawl_NullSummaryOrEmptyUrl_ThrowsException() {
        RaceCrawler crawler = new RaceCrawler(url -> "<html></html>", parser, mapper);

        assertThrows(RaceCrawlerException.class, () -> crawler.crawl((RaceSummaryInfo) null));

        RaceSummaryInfo summary = new RaceSummaryInfo("202630070101", "", "1R", "Test", "Raw", "14:15", "1000m", 1000, "Dirt", "門別", "30", "晴", "良");
        assertThrows(RaceCrawlerException.class, () -> crawler.crawl(summary));
    }

    @Test
    void crawl_SuccessFlow_ReturnsRaceInfo() {
        String url = "https://nar.netkeiba.com/race/result.html?race_id=202630070101";
        String html = createSampleRaceHtml("202630070101", "1R", "北のハードワーカー菊地広人賞(2歳)");

        AtomicReference<String> requestedUrl = new AtomicReference<>();
        HtmlProvider htmlProvider = targetUrl -> {
            requestedUrl.set(targetUrl);
            return html;
        };

        RaceCrawler crawler = new RaceCrawler(htmlProvider, parser, mapper);
        RaceSummaryInfo summary = new RaceSummaryInfo("202630070101", url, "1R", "北のハードワーカー菊地広人賞(2歳)", "Title", "14:15", "1000m", 1000, "Dirt", "門別", "30", "晴", "良");

        RaceInfo result = crawler.crawl(summary);

        assertNotNull(result);
        assertEquals(url, requestedUrl.get());
        assertEquals("202630070101", result.getRaceId());
        assertEquals("1R", result.getRaceNumber());
        assertEquals("北のハードワーカー菊地広人賞(2歳)", result.getRaceName());
        assertEquals("COMPLETED", result.getStatus());
    }

    @Test
    void crawl_RedirectUrl_LogsWarningAndCompletes() {
        String originalUrl = "https://nar.netkeiba.com/race/result.html?race_id=202630070101";
        String html = createSampleRaceHtml("202630070101", "1R", "Redirect Race");

        HtmlProvider htmlProvider = targetUrl -> html;
        RaceCrawler crawler = new RaceCrawler(htmlProvider, parser, mapper);

        RaceSummaryInfo summary = new RaceSummaryInfo("202630070101", originalUrl, "1R", "Redirect Race", "Title", "14:15", "1000m", 1000, "Dirt", "門別", "30", "晴", "良");

        RaceInfo result = crawler.crawl(summary);
        assertNotNull(result);
        assertEquals("202630070101", result.getRaceId());
    }

    @Test
    void crawl_ParserError_ThrowsRaceCrawlerException() {
        String url = "https://nar.netkeiba.com/race/result.html?race_id=202630070101";
        HtmlProvider htmlProvider = targetUrl -> "<html><body><div>Invalid HTML without result table</div></body></html>";

        RaceCrawler crawler = new RaceCrawler(htmlProvider, parser, mapper);
        RaceSummaryInfo summary = new RaceSummaryInfo("202630070101", url, "1R", "Test", "Title", "14:15", "1000m", 1000, "Dirt", "門別", "30", "晴", "良");

        assertThrows(RaceCrawlerException.class, () -> crawler.crawl(summary));
    }

    @Test
    void crawl_HtmlProviderError_PropagatesException() {
        String url = "https://nar.netkeiba.com/race/result.html?race_id=202630070101";
        HtmlProvider htmlProvider = targetUrl -> {
            throw new RuntimeException("Connection timeout");
        };

        RaceCrawler crawler = new RaceCrawler(htmlProvider, parser, mapper);
        RaceSummaryInfo summary = new RaceSummaryInfo("202630070101", url, "1R", "Test", "Title", "14:15", "1000m", 1000, "Dirt", "門別", "30", "晴", "良");

        assertThrows(RuntimeException.class, () -> crawler.crawl(summary));
    }

    @Test
    void crawl_MaintenancePage_ThrowsRaceCrawlerException() {
        String url = "https://nar.netkeiba.com/race/result.html?race_id=202630070101";
        HtmlProvider htmlProvider = targetUrl -> "<html><body><div>ただいまメンテナンス中です</div></body></html>";

        RaceCrawler crawler = new RaceCrawler(htmlProvider, parser, mapper);
        RaceSummaryInfo summary = new RaceSummaryInfo("202630070101", url, "1R", "Test", "Title", "14:15", "1000m", 1000, "Dirt", "門別", "30", "晴", "良");

        RaceCrawlerException ex = assertThrows(RaceCrawlerException.class, () -> crawler.crawl(summary));
        assertTrue(ex.getMessage().contains("Maintenance"));
    }

    private String createSampleRaceHtml(String raceId, String raceNum, String raceName) {
        return "<html><body>" +
                "<a href='?race_id=" + raceId + "'>Canonical</a>" +
                "<div class='RaceNumWrap'>" +
                "<div class='RaceList_NameBox'>" +
                "<div class='RaceList_Item01'><div class='Race_Num Race_Fixed'><span class='RaceNum'>" + raceNum + "</span></div></div>" +
                "<div class='RaceList_Item02'>" +
                "<div class='RaceName'>" + raceName + "</div>" +
                "<div class='RaceData01'>14:15発走 / ダ1000m(右) / 天候:晴 <span class='Icon_Weather Weather01'></span> <span class='Item04'>/ 馬場:良</span></div>" +
                "<div class='RaceData02'><span>6回 門別 5日目 サラ系２歳 2歳 12頭 本賞金:50.0、14.0、10.5、7.0、3.5万円</span></div>" +
                "</div>" +
                "</div>" +
                "</div>" +
                "<table id='All_Result_Table' class='RaceTable01'>" +
                "<tbody>" +
                "<tr>" +
                "<td class='Result_Num'><div class='Rank'>1</div></td>" +
                "<td class='Num'>1</td><td class='Num'>1</td>" +
                "<td class='Horse_Info'><span class='Horse_Name'><a href='https://db.netkeiba.com/horse/2024103830/'>Test Horse</a></span><div class='Horse_Info_Detail'><span class='Detail_Left'>牡2</span></div></td>" +
                "<td class='Jockey_Info'><span class='JockeyWeight'>54.0</span></td>" +
                "<td class='Jockey'><a href='https://db.netkeiba.com/jockey/a05df/'>Jockey A</a></td>" +
                "<td class='Time'><span class='RaceTime'>1:02.4</span></td>" +
                "<td class='Odds'><span class='OddsPeople'>1</span><span class='Odds_Ninki'>1.5</span></td>" +
                "<td class='Time'>37.9</td>" +
                "<td class='Trainer'><span class='LabelGray'>北海道</span><a href='https://db.netkeiba.com/trainer/05723/'>Trainer A</a></td>" +
                "<td class='Weight'>496(0)</td>" +
                "</tr>" +
                "</tbody>" +
                "</table>" +
                "</body></html>";
    }
}
