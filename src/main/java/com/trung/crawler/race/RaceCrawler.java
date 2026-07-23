package com.trung.crawler.race;

import com.trung.crawler.core.BaseCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.RaceCrawlerException;
import com.trung.model.RaceInfo;
import com.trung.model.RaceSummaryInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.SeleniumHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class RaceCrawler extends BaseCrawler<RaceNode, RaceInfo> {

    public RaceCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, RaceParser parser) {
        this(driver, browserManager, waitUtil, parser, new RaceMapper());
    }

    public RaceCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                        RaceParser parser, RaceMapper mapper) {
        super(new SeleniumHtmlProvider(
                        driver,
                        browserManager,
                        waitUtil,
                        By.id(RaceSelectors.RESULT_TABLE_ID)
                ),
                parser,
                mapper);
    }

    public RaceCrawler(HtmlProvider htmlProvider, RaceParser parser, RaceMapper mapper) {
        super(htmlProvider, parser, mapper);
    }

    public RaceInfo crawl(RaceSummaryInfo summaryInfo) {
        if (summaryInfo == null) {
            throw new RaceCrawlerException("RaceSummaryInfo cannot be null.");
        }

        String url = summaryInfo.getRaceUrl();
        if (url == null || url.isBlank()) {
            throw new RaceCrawlerException("Race URL cannot be null or blank.");
        }

        logger.info("Starting race crawl for URL: {}", url);
        logger.info("Opening page: {}", url);
        logger.info("Waiting for result table...");

        List<RaceInfo> results = super.crawl(url);
        if (results == null || results.isEmpty()) {
            throw new RaceCrawlerException("Failed to crawl RaceInfo for URL: " + url);
        }

        logger.info("Completed race crawl");
        return results.get(0);
    }
}
