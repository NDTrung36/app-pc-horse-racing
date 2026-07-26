package com.trung.factory;

import com.trung.config.SeleniumConfig;
import com.trung.crawler.racelist.RaceListCrawler;
import com.trung.crawler.racelist.RaceListMapper;
import com.trung.crawler.racelist.RaceListParser;
import com.trung.crawler.racelist.RaceListSelectors;
import com.trung.crawler.racelist.RaceListUrlBuilder;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.SeleniumHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RaceListCrawlerFactory {
    private final DriverFactory driverFactory;
    private final SeleniumConfig seleniumConfig;

    public RaceListCrawlerFactory() {
        this(new SeleniumConfig());
    }

    public RaceListCrawlerFactory(SeleniumConfig seleniumConfig) {
        this(new DriverFactory(seleniumConfig), seleniumConfig);
    }

    public RaceListCrawlerFactory(DriverFactory driverFactory, SeleniumConfig seleniumConfig) {
        this.driverFactory = driverFactory;
        this.seleniumConfig = seleniumConfig;
    }

    public WebDriver createDriver() {
        return driverFactory.createDriver();
    }

    public RaceListCrawler createRaceListCrawler(WebDriver driver) {
        BrowserManager browserManager = new BrowserManager(driver);
        WaitUtil waitUtil = new WaitUtil(driver, seleniumConfig.getPageLoadTimeout());
        SeleniumHtmlProvider htmlProvider = new SeleniumHtmlProvider(
                driver,
                browserManager,
                waitUtil,
                By.cssSelector(RaceListSelectors.TABLE)
        );

        RaceListUrlBuilder urlBuilder = new RaceListUrlBuilder();
        RaceListParser parser = new RaceListParser();
        RaceListMapper mapper = new RaceListMapper();

        return new RaceListCrawler(htmlProvider, urlBuilder, parser, mapper);
    }
}
