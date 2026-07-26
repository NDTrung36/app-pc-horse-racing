package com.trung.task;

import com.trung.crawler.calendar.CalendarCrawler;
import com.trung.model.RaceListInfo;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public class CalendarCrawlTask implements Runnable {
    private final CalendarCrawler crawler;
    private final WebDriver driver;
    private final String yearStr;
    private final String monthStr;
    private final CrawlTaskListener listener;
    private final AtomicBoolean driverClosed = new AtomicBoolean(false);
    private volatile boolean running = true;

    public CalendarCrawlTask(CalendarCrawler crawler, WebDriver driver, String yearStr, String monthStr, CrawlTaskListener listener) {
        this.crawler = Objects.requireNonNull(crawler, "crawler must not be null");
        this.driver = driver;
        this.yearStr = yearStr;
        this.monthStr = monthStr;
        this.listener = Objects.requireNonNull(listener, "listener must not be null");
    }

    @Override
    public void run() {
        int year;
        int month;
        try {
            year = Integer.parseInt(yearStr != null ? yearStr.trim() : "");
            month = Integer.parseInt(monthStr != null ? monthStr.trim() : "");
        } catch (NumberFormatException e) {
            listener.appendLog("Invalid year or month format.");
            listener.updateStatus("Failed");
            listener.onTaskCompleted();
            return;
        }

        listener.updateStatus("Running...");
        listener.appendLog("Starting Calendar Crawl...");
        listener.updateProgress(0.1);

        try {
            if (!running) return;
            listener.appendLog("Opening Chrome...");
            listener.updateProgress(0.3);

            if (!running) return;
            listener.appendLog("Opening Calendar...");
            listener.appendLog("Waiting document ready...");
            listener.appendLog("Parsing HTML...");

            List<RaceListInfo> result = crawler.crawl(year, month);
            listener.updateProgress(0.9);

            if (!running) return;
            listener.appendLog("Found " + result.size() + " Race List");
            for (RaceListInfo info : result) {
                listener.appendLog(info.getKaisaiId());
                listener.appendLog(info.getRacetrackName());
                listener.appendLog(info.getRaceListUrl());
                listener.appendLog("");
            }

            listener.updateProgress(1.0);
            listener.updateStatus("Completed");
            listener.appendLog("Completed");

        } catch (Exception e) {
            if (!running) {
                listener.appendLog("Task was cancelled.");
                listener.updateStatus("Stopped");
            } else {
                listener.appendLog("Error: " + e.getMessage());
                listener.updateStatus("Error");
            }
        } finally {
            closeDriver();
            listener.onTaskCompleted();
        }
    }

    public void cancel() {
        this.running = false;
        closeDriver();
    }

    private void closeDriver() {
        if (driver != null && driverClosed.compareAndSet(false, true)) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
        }
    }
}
