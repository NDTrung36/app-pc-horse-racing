package com.trung.crawler.horse;

import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.HorseCrawlerException;
import com.trung.model.HorseInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HorseCrawlerTest {

    private HorseParser parser;
    private HorseMapper mapper;

    @BeforeEach
    void setUp() {
        parser = new HorseParser();
        mapper = new HorseMapper();
    }

    @Test
    void crawl_NullOrBlankUrl_ThrowsException() {
        HtmlProvider htmlProvider = targetUrl -> createSampleHorseHtml();
        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);

        assertThrows(HorseCrawlerException.class, () -> crawler.crawl(null));
        assertThrows(HorseCrawlerException.class, () -> crawler.crawl(""));
        assertThrows(HorseCrawlerException.class, () -> crawler.crawl("   "));
        assertThrows(HorseCrawlerException.class, () -> crawler.crawlHorse(null));
    }

    @Test
    void crawl_ValidUrl_CrawlsSuccessfully() {
        String url = "https://db.netkeiba.com/horse/2024103830/";
        String html = createSampleHorseHtml();
        HtmlProvider htmlProvider = targetUrl -> html;

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);

        List<HorseInfo> list = crawler.crawl(url);
        assertNotNull(list);
        assertEquals(1, list.size());

        HorseInfo info = crawler.crawlHorse(url);
        assertNotNull(info);
        assertEquals("リュウノアキレス", info.getHorseName());
        assertEquals("MALE", info.getProfile().getSex());
        assertEquals("05723", info.getProfile().getTrainerId());
        assertEquals("099031", info.getProfile().getOwnerId());
        assertEquals("560208", info.getProfile().getBreederId());
    }

    // BUG 1: Horse ID must be extracted from the crawled URL
    @Test
    void crawl_HorseId_ExtractedFromUrl() {
        String url = "https://db.netkeiba.com/horse/2022102162/";
        // HTML deliberately has no 通算成績 link → horseId can only come from URL
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='horse_title'><h1>テスト馬</h1><p class='txt_01'>牡3歳 栗毛</p></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>生年月日</th><td>2022年3月10日</td></tr>" +
                "</tbody></table>" +
                "</body></html>";
        HtmlProvider htmlProvider = targetUrl -> html;

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);
        HorseInfo info = crawler.crawlHorse(url);

        assertNotNull(info);
        assertEquals("2022102162", info.getProfile().getHorseId(),
                "Horse ID must be extracted from the URL, not from DOM");
    }

    // BUG 2: Owner with full-width space in th label
    @Test
    void crawl_Owner_WithFullWidthSpaceInLabel_MapsCorrectly() {
        String url = "https://db.netkeiba.com/horse/2024103830/";
        // Simulate th containing ideographic space \u3000 between 馬 and 主
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='horse_title'><h1>テスト馬</h1></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>\u99ac\u4e3b</th><td><a href='/owner/099031/'>蓑島竜一</a></td></tr>" +
                "</tbody></table>" +
                "</body></html>";
        HtmlProvider htmlProvider = targetUrl -> html;

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);
        HorseInfo info = crawler.crawlHorse(url);

        assertNotNull(info);
        assertEquals("099031", info.getProfile().getOwnerId(),
                "Owner ID must be resolved even when th label contains ideographic/NBSP spaces");
    }

    // BUG 3/4: Race History parsed when table exists but NOT under #HorseInfo
    @Test
    void crawl_RaceHistory_ParsedWithoutHorseInfoWrapper() {
        String url = "https://db.netkeiba.com/horse/2024103830/";
        // table.db_h_race_results is a direct child of body, NOT wrapped in #HorseInfo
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
                "<td>2</td>" +
                "<td><a href='/jockey/result/recent/a05df/'>阿部龍</a></td>" +
                "<td>ダ1000</td>" +
                "<td>良</td>" +
                "<td>1:01.9</td>" +
                "</tr></tbody></table>" +
                "</body></html>";
        HtmlProvider htmlProvider = targetUrl -> html;

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);
        HorseInfo info = crawler.crawlHorse(url);

        assertNotNull(info);
        assertFalse(info.getRaceHistories().isEmpty(),
                "Race History must be parsed even when NOT wrapped inside #HorseInfo");
        assertEquals("ダ1000", info.getRaceHistories().get(0).getDistance());
    }

    // BUG 3: No timeout when horse has no race history
    @Test
    void crawl_NoRaceHistory_ContinuesWithoutBlocking() {
        String url = "https://db.netkeiba.com/horse/2024103830/";
        String html = "<html><body id='horse_detail' class='db'>" +
                "<div class='horse_title'><h1>テスト馬</h1></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>生年月日</th><td>2024年1月1日</td></tr>" +
                "</tbody></table>" +
                "</body></html>";
        HtmlProvider htmlProvider = targetUrl -> html;

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);
        HorseInfo info = crawler.crawlHorse(url);

        assertNotNull(info);
        assertTrue(info.getRaceHistories().isEmpty(),
                "Race History must be empty (not an error) when horse has no race history");
    }

    @Test
    void crawl_MaintenancePage_ThrowsException() {
        String url = "https://db.netkeiba.com/horse/2024103830/";
        String html = "<html><body id='horse_detail'>ただいまメンテナンス中です</body></html>";
        HtmlProvider htmlProvider = targetUrl -> html;

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);

        assertThrows(HorseCrawlerException.class, () -> crawler.crawl(url));
    }

    @Test
    void crawl_WrongPage_ThrowsException() {
        String url = "https://db.netkeiba.com/horse/2024103830/";
        String html = "<html><body><div>Wrong page</div></body></html>";
        HtmlProvider htmlProvider = targetUrl -> html;

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);

        assertThrows(HorseCrawlerException.class, () -> crawler.crawl(url));
    }

    @Test
    void crawl_HtmlProviderThrowsException_WrapsInHorseCrawlerException() {
        String url = "https://db.netkeiba.com/horse/2024103830/";
        HtmlProvider htmlProvider = targetUrl -> {
            throw new RuntimeException("Network error");
        };

        HorseCrawler crawler = new HorseCrawler(htmlProvider, parser, mapper);

        assertThrows(HorseCrawlerException.class, () -> crawler.crawl(url));
    }

    private String createSampleHorseHtml() {
        return "<html><body id='horse_detail' class='db'>" +
                "<div class='db_head'><div class='horse_title'>" +
                "<h1>リュウノアキレス</h1>" +
                "<p class='txt_01'>牡2歳　鹿毛</p>" +
                "</div></div>" +
                "<table class='db_prof_table'><tbody>" +
                "<tr><th>生年月日</th><td>2024年2月17日</td></tr>" +
                "<tr><th>調教師</th><td><a href='/trainer/05723/'>川島雅人</a> (北海道)</td></tr>" +
                "<tr><th>馬主</th><td><a href='/owner/099031/'>蓑島竜一</a></td></tr>" +
                "<tr><th>生産者</th><td><a href='/breeder/560208/'>村上欽哉牧場</a></td></tr>" +
                "<tr><th>通算成績</th><td><a href='/horse/2024103830/'>3戦1勝</a></td></tr>" +
                "</tbody></table>" +
                "</body></html>";
    }
}
