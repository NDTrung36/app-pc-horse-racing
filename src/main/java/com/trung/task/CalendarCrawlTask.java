package com.trung.task;

import com.trung.config.CrawlConfiguration;
import com.trung.config.SeleniumConfig;
import com.trung.controller.MainController;
import com.trung.crawler.calendar.CalendarCrawler;
import com.trung.crawler.calendar.CalendarMapper;
import com.trung.crawler.calendar.CalendarParser;
import com.trung.crawler.calendar.CalendarUrlBuilder;
import com.trung.factory.DriverFactory;
import com.trung.model.RaceListInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class CalendarCrawlTask implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(CalendarCrawlTask.class);

    private final String yearStr;
    private final String monthStr;
    private final MainController controller;
    private final CrawlExecutionGate gate;
    private volatile WebDriver driver;

    public CalendarCrawlTask(String yearStr, String monthStr, MainController controller, CrawlExecutionGate gate) {
        this.yearStr = yearStr;
        this.monthStr = monthStr;
        this.controller = controller;
        this.gate = gate;
    }

    @Override
    public void run() {
        CrawlState finalState = CrawlState.COMPLETED;
        String finalMessage = "Completed";
        int year;
        int month;
        BrowserManager browserManager = null;
        WaitUtil waitUtil = null;

        try {
            if (!awaitNextCheckpoint()) {
                finalState = CrawlState.STOPPED;
                finalMessage = "Stopped";
                return;
            }

            if (CrawlConfiguration.DEVELOPMENT_MODE) {
                String devBanner = "==================================================\n" +
                        "Development Mode Enabled\n" +
                        "Maximum traversal per stage = " + CrawlConfiguration.MAX_CALENDAR_ITEMS + "\n" +
                        "Calendar -> RaceList -> Race -> Horse\n" +
                        "==================================================";
                logger.info("Development Mode Enabled. Max items per stage = {}", CrawlConfiguration.MAX_CALENDAR_ITEMS);
                controller.appendLog(devBanner);
            }

            try {
                year = Integer.parseInt(yearStr != null ? yearStr.trim() : "");
                month = Integer.parseInt(monthStr != null ? monthStr.trim() : "");
            } catch (NumberFormatException e) {
                finalState = CrawlState.ERROR;
                finalMessage = "Error";
                controller.updateStatus("Error");
                controller.appendLog("Error: Invalid year or month format.");
                logger.warn("Invalid year or month format.", e);
                return;
            }

            if (!awaitNextCheckpoint()) {
                finalState = CrawlState.STOPPED;
                finalMessage = "Stopped";
                return;
            }

            controller.updateStatus("Opening Chrome...");
            controller.updateProgress(0.10);
            driver = new DriverFactory(new SeleniumConfig(false, 30)).createDriver();
            browserManager = new BrowserManager(driver);
            waitUtil = new WaitUtil(driver);

            if (!awaitNextCheckpoint()) {
                finalState = CrawlState.STOPPED;
                finalMessage = "Stopped";
                return;
            }

            controller.updateStatus("Opening Calendar...");
            controller.updateProgress(0.15);

            CalendarCrawler calendarCrawler = new CalendarCrawler(
                    driver,
                    browserManager,
                    waitUtil,
                    new CalendarUrlBuilder(),
                    new CalendarParser(),
                    new CalendarMapper()
            );

            if (!awaitNextCheckpoint()) {
                finalState = CrawlState.STOPPED;
                finalMessage = "Stopped";
                return;
            }

            controller.updateStatus("Parsing Calendar...");
            List<RaceListInfo> raceListInfos = calendarCrawler.crawl(year, month);

            if (!awaitNextCheckpoint()) {
                finalState = CrawlState.STOPPED;
                finalMessage = "Stopped";
                return;
            }

            if (CrawlConfiguration.DEVELOPMENT_MODE && raceListInfos != null && raceListInfos.size() > CrawlConfiguration.MAX_CALENDAR_ITEMS) {
                logger.info("RaceList limit reached ({}). Remaining race lists skipped.", CrawlConfiguration.MAX_CALENDAR_ITEMS);
                controller.appendLog("RaceList limit reached (" + CrawlConfiguration.MAX_CALENDAR_ITEMS + "). Remaining race lists skipped.");
                raceListInfos = new ArrayList<>(raceListInfos.subList(0, CrawlConfiguration.MAX_CALENDAR_ITEMS));
            }

            int count = raceListInfos != null ? raceListInfos.size() : 0;
            controller.updateStatus("Found " + count + " Race List");
            controller.appendLog("Found " + count + " Race List");
            controller.updateProgress(0.20);

            if (raceListInfos == null || raceListInfos.isEmpty()) {
                finalState = CrawlState.COMPLETED;
                finalMessage = "Completed";
                return;
            }

            controller.updateStatus("Loading Race List");
            controller.appendLog("Loading Race List...");

            RaceListCrawlTask raceListTask = new RaceListCrawlTask(
                    controller,
                    driver,
                    browserManager,
                    waitUtil,
                    gate
            );
            raceListTask.crawl(raceListInfos);

            if (gate.isStopRequested()) {
                finalState = CrawlState.STOPPED;
                finalMessage = "Stopped";
                return;
            }

            controller.updateProgress(1.0);
            controller.updateStatus("Completed");
        } catch (Exception e) {
            if (gate.isStopRequested()) {
                finalState = CrawlState.STOPPED;
                finalMessage = "Stopped";
                logger.info("Calendar crawl cancelled.");
            } else {
                finalState = CrawlState.ERROR;
                finalMessage = "Error";
                controller.updateStatus("Error");
                controller.appendLog("Error: " + resolveErrorMessage(e));
                logger.error("Calendar crawl failed.", e);
            }
        } finally {
            closeDriver();
            appendFinalLog(finalState);
            controller.onTaskFinished(finalState, finalMessage);
        }
    }

    public boolean pause() {
        return gate.pause();
    }

    public boolean resume() {
        return gate.resume();
    }

    public boolean cancel() {
        boolean accepted = gate.stop();
        closeDriver();
        return accepted;
    }

    private boolean awaitNextCheckpoint() {
        return gate.awaitIfPausedOrStopped();
    }

    private void appendFinalLog(CrawlState finalState) {
        switch (finalState) {
            case COMPLETED -> controller.appendLog("Task Completed");
            case STOPPED -> controller.appendLog("Task Stopped");
            case ERROR -> controller.appendLog("Task Failed");
            default -> {
            }
        }
    }

    private void closeDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            } finally {
                driver = null;
            }
        }
    }

    private String resolveErrorMessage(Throwable throwable) {
        if (throwable == null) {
            return "Unknown error";
        }

        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }

        String message = current.getMessage();
        if (message == null || message.isBlank()) {
            message = throwable.getClass().getSimpleName();
        }
        return message;
    }
}
