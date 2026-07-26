package com.trung.factory;

import com.trung.config.SeleniumConfig;
import com.trung.crawler.calendar.CalendarCrawler;
import com.trung.crawler.calendar.CalendarMapper;
import com.trung.crawler.calendar.CalendarParser;
import com.trung.crawler.calendar.CalendarSelectors;
import com.trung.crawler.calendar.CalendarUrlBuilder;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.SeleniumHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CalendarCrawlerFactory {
    private final DriverFactory driverFactory;
    private final SeleniumConfig seleniumConfig;

    public CalendarCrawlerFactory() {
        this(new SeleniumConfig());
    }

    public CalendarCrawlerFactory(SeleniumConfig seleniumConfig) {
        this(new DriverFactory(seleniumConfig), seleniumConfig);
    }

    public CalendarCrawlerFactory(DriverFactory driverFactory, SeleniumConfig seleniumConfig) {
        this.driverFactory = driverFactory;
        this.seleniumConfig = seleniumConfig;
    }

    public WebDriver createDriver() {
        return driverFactory.createDriver();
    }

    public CalendarCrawler createCalendarCrawler(WebDriver driver) {
        BrowserManager browserManager = new BrowserManager(driver);
        WaitUtil waitUtil = new WaitUtil(driver, seleniumConfig.getPageLoadTimeout());
        SeleniumHtmlProvider htmlProvider = new SeleniumHtmlProvider(
                driver,
                browserManager,
                waitUtil,
                By.cssSelector(CalendarSelectors.TABLE)
        );

        CalendarUrlBuilder urlBuilder = new CalendarUrlBuilder();
        CalendarParser parser = new CalendarParser();
        CalendarMapper mapper = new CalendarMapper();

        return new CalendarCrawler(htmlProvider, urlBuilder, parser, mapper);
    }
}
