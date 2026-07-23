package com.trung.crawler.horse;

import com.trung.crawler.core.BaseCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.HorseCrawlerException;
import com.trung.model.HorseInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.SeleniumHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class HorseCrawler extends BaseCrawler<HorseNode, HorseInfo> {

    public HorseCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, HorseParser parser) {
        this(driver, browserManager, waitUtil, parser, new HorseMapper());
    }

    public HorseCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                        HorseParser parser, HorseMapper mapper) {
        super(new SeleniumHtmlProvider(
                        driver,
                        browserManager,
                        waitUtil,
                        By.cssSelector(HorseSelectors.PROFILE_TABLE),
                        By.cssSelector(HorseSelectors.RACE_HISTORY_TABLE),
                        By.cssSelector(HorseSelectors.PEDIGREE_TABLE)
                ),
                parser,
                mapper);
    }

    public HorseCrawler(HtmlProvider htmlProvider, HorseParser parser, HorseMapper mapper) {
        super(htmlProvider, parser, mapper);
    }

    @Override
    public List<HorseInfo> crawl(String url) {
        if (url == null || url.isBlank()) {
            throw new HorseCrawlerException("Horse URL cannot be null or blank.");
        }

        logger.info("Starting horse crawl for URL: {}", url);
        logger.info("Opening horse page...");
        logger.info("Waiting profile table...");
        logger.info("Waiting race history...");
        logger.info("Waiting pedigree...");

        List<HorseInfo> results;
        try {
            results = super.crawl(url);
        } catch (Exception e) {
            if (e instanceof HorseCrawlerException) {
                throw (HorseCrawlerException) e;
            }
            throw new HorseCrawlerException("Failed to crawl Horse URL: " + url, e);
        }

        if (results == null || results.isEmpty()) {
            throw new HorseCrawlerException("Failed to crawl HorseInfo for URL: " + url);
        }

        logger.info("Parsing profile...");
        logger.info("Parsing pedigree...");
        logger.info("Parsing history...");
        logger.info("Mapped HorseInfo");
        logger.info("Completed horse crawl");

        return results;
    }

    public HorseInfo crawlHorse(String url) {
        List<HorseInfo> results = crawl(url);
        return results.get(0);
    }
}
