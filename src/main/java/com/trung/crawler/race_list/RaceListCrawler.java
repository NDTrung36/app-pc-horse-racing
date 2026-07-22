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

public class RaceListCrawler extends BaseCrawler<RaceSummaryNode, RaceSummaryInfo> {
    public RaceListCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, RaceListParser parser) {
        this(driver, browserManager, waitUtil, parser, new RaceListMapper());
    }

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

    public RaceListCrawler(HtmlProvider htmlProvider, RaceListParser parser, RaceListMapper mapper) {
        super(htmlProvider, parser, mapper);
    }

    public List<RaceSummaryInfo> crawl(RaceListInfo raceListInfo) {
        if (raceListInfo == null) {
            throw new RaceListCrawlerException("RaceListInfo cannot be null.");
        }

        String url = raceListInfo.getRaceListUrl();
        if (url == null || url.isBlank()) {
            throw new RaceListCrawlerException("Race list URL cannot be null or blank.");
        }

        if (parser instanceof RaceListParser raceListParser) {
            raceListParser.setTargetKaisaiId(raceListInfo.getKaisaiId());
        }

        logger.info("Starting race list crawl for kaisai_id: {}, URL: {}", raceListInfo.getKaisaiId(), url);
        return super.crawl(url);
    }
}
