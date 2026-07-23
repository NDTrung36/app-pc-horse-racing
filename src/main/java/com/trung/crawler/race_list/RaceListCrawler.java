package com.trung.crawler.race_list;

import com.trung.crawler.core.BaseCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.RaceListCrawlerException;
import com.trung.model.RaceListInfo;
import com.trung.model.RaceSummaryInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.SeleniumHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

// Lớp này dùng để thu thập dữ liệu danh sách các cuộc đua từ trang web
public class RaceListCrawler extends BaseCrawler<RaceSummaryNode, RaceSummaryInfo> {
    // Constructor với các tham số cơ bản, sử dụng RaceListMapper mặc định
    public RaceListCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, RaceListParser parser) {
        this(driver, browserManager, waitUtil, parser, new RaceListMapper());
    }

    // Constructor đầy đủ với tất cả các tham số bao gồm mapper tùy chỉnh
    public RaceListCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                           RaceListParser parser, RaceListMapper mapper) {
        super(new SeleniumHtmlProvider(
                        driver,
                        browserManager,
                        waitUtil,
                        By.cssSelector(RaceListSelectors.DATE_LIST),
                        By.cssSelector(RaceListSelectors.RACE_ITEM + " > " + RaceListSelectors.CANONICAL_RACE_LINK)
                ),
                parser,
                mapper);
    }

    // Constructor với HtmlProvider tùy chỉnh
    public RaceListCrawler(HtmlProvider htmlProvider, RaceListParser parser, RaceListMapper mapper) {
        super(htmlProvider, parser, mapper);
    }

    // Phương thức chính để crawl danh sách đua dựa trên thông tin đã cho
    public List<RaceSummaryInfo> crawl(RaceListInfo raceListInfo) {
        // Kiểm tra RaceListInfo không được null
        if (raceListInfo == null) {
            throw new RaceListCrawlerException("RaceListInfo cannot be null.");
        }

        // Lấy URL từ thông tin danh sách đua
        String url = raceListInfo.getRaceListUrl();
        // Kiểm tra URL không được null hoặc trống
        if (url == null || url.isBlank()) {
            throw new RaceListCrawlerException("Race list URL cannot be null or blank.");
        }

        // Nếu parser là RaceListParser, thiết lập kaisai_id (ID giải đua)
        if (parser instanceof RaceListParser raceListParser) {
            raceListParser.setTargetKaisaiId(raceListInfo.getKaisaiId());
        }

        // Ghi log thông tin bắt đầu crawl
        logger.info("Starting race list crawl for kaisai_id: {}, URL: {}", raceListInfo.getKaisaiId(), url);
        // Gọi phương thức crawl cha để thực hiện việc thu thập dữ liệu
        return super.crawl(url);
    }
}