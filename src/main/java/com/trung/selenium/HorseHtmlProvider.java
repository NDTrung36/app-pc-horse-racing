package com.trung.selenium;

import com.trung.crawler.core.HtmlProvider;
import com.trung.crawler.horse.HorseSelectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Horse-specific HtmlProvider.
 *
 * Wait strategy:
 *   Profile table  → Required  (defaultTimeout from WaitUtil)
 *   Pedigree table → Required  (defaultTimeout from WaitUtil)
 *   Race History   → Optional  (2 seconds — many horses have no history)
 */
public class HorseHtmlProvider implements HtmlProvider {
    private static final Logger logger = LoggerFactory.getLogger(HorseHtmlProvider.class);

    /** Short optional wait for race history — avoids 10-second penalty on new horses */
    private static final Duration OPTIONAL_WAIT = Duration.ofSeconds(2);

    private final WebDriver driver;
    private final BrowserManager browserManager;
    private final WaitUtil waitUtil;

    public HorseHtmlProvider(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil) {
        this.driver = driver;
        this.browserManager = browserManager;
        this.waitUtil = waitUtil;
    }

    @Override
    public String getHtml(String requestedUrl) {
        logger.info("Opening horse page: {}", requestedUrl);
        browserManager.open(requestedUrl);

        String currentUrl = browserManager.currentUrl();
        if (!currentUrl.equalsIgnoreCase(requestedUrl)) {
            logger.warn("Redirect detected! Requested: '{}', Current: '{}'", requestedUrl, currentUrl);
        }

        logger.info("Waiting for document ready...");
        waitUtil.waitDocumentReady();

        // Required: profile table
        try {
            waitUtil.waitPresence(By.cssSelector(HorseSelectors.PROFILE_TABLE));
            logger.info("Profile table found.");
        } catch (Exception e) {
            logger.warn("Profile table not found within timeout. Continuing. Cause: {}", e.getMessage());
        }

        // Required: pedigree table
        try {
            waitUtil.waitPresence(By.cssSelector(HorseSelectors.PEDIGREE_TABLE));
            logger.info("Pedigree table found.");
        } catch (Exception e) {
            logger.warn("Pedigree table not found within timeout. Continuing. Cause: {}", e.getMessage());
        }

        // Optional: race history — short wait only
        try {
            waitUtil.waitPresenceWithTimeout(By.cssSelector(HorseSelectors.RACE_HISTORY_TABLE), OPTIONAL_WAIT);
            logger.info("Race history table found.");
        } catch (Exception e) {
            logger.info("Race history table not present (new horse or no history). Continuing.");
        }

        return driver.getPageSource();
    }
}
