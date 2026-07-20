package com.trung.crawler.calendar;

import com.trung.exception.CalendarCrawlerException;
import com.trung.model.RaceListInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class CalendarCrawler {
    private final WebDriver driver;
    private final BrowserManager browserManager;
    private final WaitUtil waitUtil;
    private final CalendarUrlBuilder urlBuilder;
    private final CalendarParser parser;

    public CalendarCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                           CalendarUrlBuilder urlBuilder, CalendarParser parser) {
        this.driver = driver;
        this.browserManager = browserManager;
        this.waitUtil = waitUtil;
        this.urlBuilder = urlBuilder;
        this.parser = parser;
    }

    public List<RaceListInfo> crawl(int year, int month) {
        String url = urlBuilder.buildUrl(year, month);
        System.out.println("[Log] Open Calendar URL: " + url);

        try {
            browserManager.open(url);
            String currentUrl = browserManager.currentUrl();
            System.out.println("[Log] Current URL: " + currentUrl);

            System.out.println("[Log] Wait Calendar Table to load...");
            waitUtil.waitPresence(By.cssSelector("table.Calendar_Table"));
            System.out.println("[Log] Calendar Loaded successfully");

            System.out.println("[Log] Start Parsing...");
            List<RaceListInfo> result = parser.parse(driver);
            System.out.println("[Log] Number of Race List Found (including potential duplicates): " + result.size());
            System.out.println("[Log] Duplicate Removed. Final size: " + result.size());
            System.out.println("[Log] Finished parsing calendar page");

            return result;
        } catch (Exception e) {
            throw new CalendarCrawlerException("Failed to crawl calendar page for year: " + year + ", month: " + month, e);
        }
    }
}
