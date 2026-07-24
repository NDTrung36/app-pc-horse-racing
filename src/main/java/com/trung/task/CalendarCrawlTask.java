package com.trung.task;

import com.trung.config.SeleniumConfig;
import com.trung.controller.MainController;
import com.trung.crawler.calendar.CalendarCrawler;
import com.trung.crawler.calendar.CalendarMapper;
import com.trung.crawler.calendar.CalendarParser;
import com.trung.crawler.calendar.CalendarSelectors;
import com.trung.crawler.calendar.CalendarUrlBuilder;
import com.trung.factory.DriverFactory;
import com.trung.model.RaceListInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.SeleniumHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class CalendarCrawlTask implements Runnable {
    private final String yearStr;
    private final String monthStr;
    private final MainController controller;
    private volatile boolean running = true;
    private WebDriver driver;

    public CalendarCrawlTask(String yearStr, String monthStr, MainController controller) {
        this.yearStr = yearStr;
        this.monthStr = monthStr;
        this.controller = controller;
    }

    @Override
    public void run() {
        int year;
        int month;
        try {
            year = Integer.parseInt(yearStr != null ? yearStr.trim() : "");
            month = Integer.parseInt(monthStr != null ? monthStr.trim() : "");
        } catch (NumberFormatException e) {
            controller.appendLog("Invalid year or month format.");
            controller.updateStatus("Failed");
            controller.onTaskCompleted();
            return;
        }

        controller.updateStatus("Running...");
        controller.appendLog("Starting Calendar Crawl...");
        controller.updateProgress(0.1);

        try {
            if (!running) return;
            controller.appendLog("Opening Chrome...");
            SeleniumConfig config = new SeleniumConfig();
            DriverFactory factory = new DriverFactory(config);
            driver = factory.createDriver();
            BrowserManager browserManager = new BrowserManager(driver);
            WaitUtil waitUtil = new WaitUtil(driver, config.getPageLoadTimeout());
            SeleniumHtmlProvider htmlProvider = new SeleniumHtmlProvider(
                    driver,
                    browserManager,
                    waitUtil,
                    By.cssSelector(CalendarSelectors.TABLE)
            );
            controller.updateProgress(0.3);

            CalendarUrlBuilder urlBuilder = new CalendarUrlBuilder();
            CalendarParser parser = new CalendarParser();
            CalendarMapper mapper = new CalendarMapper();

            CalendarCrawler crawler = new CalendarCrawler(htmlProvider, urlBuilder, parser, mapper);

            if (!running) return;
            controller.appendLog("Opening Calendar...");
            controller.appendLog("Waiting document ready...");
            controller.appendLog("Parsing HTML...");

            List<RaceListInfo> result = crawler.crawl(year, month);
            controller.updateProgress(0.9);

            if (!running) return;
            controller.appendLog("Found " + result.size() + " Race List");
            for (RaceListInfo info : result) {
                controller.appendLog(info.getKaisaiId());
                controller.appendLog(info.getRacetrackName());
                controller.appendLog(info.getRaceListUrl());
                controller.appendLog("");
            }

            controller.updateProgress(1.0);
            controller.updateStatus("Completed");
            controller.appendLog("Completed");

        } catch (Exception e) {
            if (!running) {
                controller.appendLog("Task was cancelled.");
                controller.updateStatus("Stopped");
            } else {
                controller.appendLog("Error: " + e.getMessage());
                controller.updateStatus("Error");
            }
        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception ignored) {
                }
            }
            controller.onTaskCompleted();
        }
    }

    public void cancel() {
        this.running = false;
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
        }
    }
}
