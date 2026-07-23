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
