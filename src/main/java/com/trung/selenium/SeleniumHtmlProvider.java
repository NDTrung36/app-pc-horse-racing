package com.trung.selenium;

import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.SeleniumException;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public final class SeleniumHtmlProvider implements HtmlProvider {
    private static final Logger logger = LoggerFactory.getLogger(SeleniumHtmlProvider.class);

    private final WebDriver driver;
    private final BrowserManager browserManager;
    private final WaitUtil waitUtil;
    private final By[] elementLocatorsToWait;

    public SeleniumHtmlProvider(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, By... elementLocatorsToWait) {
        this.driver = Objects.requireNonNull(driver, "driver");
        this.browserManager = Objects.requireNonNull(browserManager, "browserManager");
        this.waitUtil = Objects.requireNonNull(waitUtil, "waitUtil");
        this.elementLocatorsToWait = elementLocatorsToWait;
    }

    @Override
    public String getHtml(String requestedUrl) {
        if (requestedUrl == null || requestedUrl.isBlank()) {
            throw new SeleniumException("Requested URL cannot be blank");
        }

        logger.debug("Opening page URL: {}", requestedUrl);
        browserManager.open(requestedUrl);

        String currentUrl = browserManager.currentUrl();
        if (!currentUrl.equalsIgnoreCase(requestedUrl)) {
            logger.warn("Redirect detected. Requested: '{}', Current: '{}'", requestedUrl, currentUrl);
            throw new SeleniumException("Redirect detected from '" + requestedUrl + "' to '" + currentUrl + "'");
        }

        logger.debug("Waiting for document.readyState == 'complete'...");
        waitUtil.waitDocumentReady();

        if (elementLocatorsToWait != null) {
            for (By locator : elementLocatorsToWait) {
                if (locator == null) {
                    continue;
                }
                logger.debug("Waiting for element presence: {}", locator);
                waitUtil.waitPresence(locator);
            }
        }

        try {
            return driver.getPageSource();
        } catch (Exception e) {
            throw new SeleniumException("Failed to retrieve page source for URL: " + requestedUrl, e);
        }
    }
}
