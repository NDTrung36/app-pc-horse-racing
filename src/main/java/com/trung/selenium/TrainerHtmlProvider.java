package com.trung.selenium;

import com.trung.crawler.core.HtmlProvider;
import com.trung.crawler.trainer.TrainerSelectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Trainer-specific HtmlProvider.
 *
 * Rules:
 *   - Opens ONE URL per getHtml(url) call.
 *   - Profile URL (/trainer/{id}/) → Required wait for profile table.
 *   - Race History URL (/trainer/race.html?id={id}) → Optional wait (3s) for history table.
 *
 * TODO: Future Refactoring — Consider extracting a common BaseDetailHtmlProvider when implementing
 * OwnerHtmlProvider, BreederHtmlProvider, and JockeyHtmlProvider to share single-page & multi-page wait logic.
 */
public class TrainerHtmlProvider implements HtmlProvider {
    private static final Logger logger = LoggerFactory.getLogger(TrainerHtmlProvider.class);

    /** Short optional wait for race history page */
    private static final Duration OPTIONAL_WAIT = Duration.ofSeconds(3);

    private final WebDriver driver;
    private final BrowserManager browserManager;
    private final WaitUtil waitUtil;

    public TrainerHtmlProvider(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil) {
        this.driver = driver;
        this.browserManager = browserManager;
        this.waitUtil = waitUtil;
    }

    @Override
    public String getHtml(String requestedUrl) {
        logger.info("Opening trainer page: {}", requestedUrl);
        browserManager.open(requestedUrl);

        String currentUrl = browserManager.currentUrl();
        if (!currentUrl.equalsIgnoreCase(requestedUrl)) {
            logger.warn("Redirect detected! Requested: '{}', Current: '{}'", requestedUrl, currentUrl);
        }

        logger.info("Waiting for document ready...");
        waitUtil.waitDocumentReady();

        boolean isHistoryPage = requestedUrl.contains("race.html");

        if (isHistoryPage) {
            logger.info("Waiting history table...");
            try {
                waitUtil.waitPresenceWithTimeout(By.cssSelector(TrainerSelectors.RACE_HISTORY_TABLE), OPTIONAL_WAIT);
                logger.info("Race history table found.");
            } catch (Exception e) {
                logger.info("Race history table not present (new trainer or no history). Continuing.");
            }
        } else {
            logger.info("Waiting profile...");
            try {
                waitUtil.waitPresence(By.cssSelector(TrainerSelectors.PROFILE_TABLE));
                logger.info("Profile table found.");
            } catch (Exception e) {
                logger.warn("Profile table not found within timeout. Continuing. Cause: {}", e.getMessage());
            }
        }

        return driver.getPageSource();
    }
}
