package com.trung.crawler.horse;

import com.trung.crawler.core.BaseCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.HorseCrawlerException;
import com.trung.model.HorseInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.HorseHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class HorseCrawler extends BaseCrawler<HorseNode, HorseInfo> {

    public HorseCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, HorseParser parser) {
        this(driver, browserManager, waitUtil, parser, new HorseMapper());
    }

    public HorseCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                        HorseParser parser, HorseMapper mapper) {
        super(new HorseHtmlProvider(driver, browserManager, waitUtil),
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

        // Pass horse URL down to parser so it can extract horseId from the URL itself
        if (parser instanceof HorseParser horseParser) {
            horseParser.setCurrentUrl(url);
        }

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

        return results;
    }

    public HorseInfo crawlHorse(String url) {
        List<HorseInfo> results = crawl(url);
        return results.get(0);
    }
}
