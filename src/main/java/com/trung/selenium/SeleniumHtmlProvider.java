package com.trung.selenium;

import com.trung.crawler.core.HtmlProvider;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SeleniumHtmlProvider implements HtmlProvider {
    private static final Logger logger = LoggerFactory.getLogger(SeleniumHtmlProvider.class);

    private final WebDriver driver;
    private final BrowserManager browserManager;
    private final WaitUtil waitUtil;
    private final By[] elementLocatorsToWait;

    public SeleniumHtmlProvider(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, By... elementLocatorsToWait) {
        this.driver = driver;
        this.browserManager = browserManager;
        this.waitUtil = waitUtil;
        this.elementLocatorsToWait = elementLocatorsToWait;
    }

    @Override
    public String getHtml(String requestedUrl) {
        logger.info("Opening page URL: {}", requestedUrl);
        browserManager.open(requestedUrl);

        String currentUrl = browserManager.currentUrl();
        if (!currentUrl.equalsIgnoreCase(requestedUrl)) {
            logger.warn("Redirect detected! Requested: '{}', Current: '{}'", requestedUrl, currentUrl);
        } else {
            logger.info("Opened URL successfully: {}", currentUrl);
        }

        logger.info("Waiting for document.readyState == 'complete'...");
        waitUtil.waitDocumentReady();

        if (elementLocatorsToWait != null) {
            for (By locator : elementLocatorsToWait) {
                logger.info("Waiting for element presence: {}", locator);
                try {
                    waitUtil.waitPresence(locator);
                } catch (Exception e) {
                    logger.warn("Element presence wait timeout or skipped for locator: {}. Cause: {}", locator, e.getMessage());
                }
            }
        }

        return driver.getPageSource();
    }
}
