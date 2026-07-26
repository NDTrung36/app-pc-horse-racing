package com.trung.manager;

import com.trung.crawler.calendar.CalendarCrawler;
import com.trung.factory.CalendarCrawlerFactory;
import com.trung.service.TaskExecutionService;
import com.trung.task.CalendarCrawlTask;
import com.trung.task.CrawlTaskListener;
import org.openqa.selenium.WebDriver;

public class CrawlManager {
    private final CrawlTaskListener listener;
    private final TaskExecutionService executionService;
    private final CalendarCrawlerFactory calendarCrawlerFactory;
    private CalendarCrawlTask currentTask;

    public CrawlManager(CrawlTaskListener listener) {
        this(listener, new TaskExecutionService(), new CalendarCrawlerFactory());
    }

    public CrawlManager(CrawlTaskListener listener, TaskExecutionService executionService, CalendarCrawlerFactory calendarCrawlerFactory) {
        this.listener = listener;
        this.executionService = executionService;
        this.calendarCrawlerFactory = calendarCrawlerFactory;
    }

    public void startCrawling(String year, String month) {
        WebDriver driver = calendarCrawlerFactory.createDriver();
        CalendarCrawler crawler = calendarCrawlerFactory.createCalendarCrawler(driver);
        currentTask = new CalendarCrawlTask(crawler, driver, year, month, listener);
        executionService.submitTask(currentTask);
    }

    public void stopCrawling() {
        if (currentTask != null) {
            currentTask.cancel();
        }
    }
}
