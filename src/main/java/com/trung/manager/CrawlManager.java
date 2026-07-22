package com.trung.manager;

import com.trung.controller.MainController;
import com.trung.service.TaskExecutionService;
import com.trung.task.CalendarCrawlTask;
import com.trung.task.CrawlExecutionGate;

public class CrawlManager {
    private final MainController controller;
    private final TaskExecutionService executionService;
    private volatile CalendarCrawlTask currentTask;

    public CrawlManager(MainController controller) {
        this.controller = controller;
        this.executionService = new TaskExecutionService();
    }

    public void startCrawling(String year, String month) {
        if (currentTask != null) {
            return;
        }
        CrawlExecutionGate gate = new CrawlExecutionGate();
        currentTask = new CalendarCrawlTask(year, month, controller, gate);
        controller.onTaskStarted("Starting Calendar Crawl...");
        controller.appendLog("Starting Calendar Crawl...");
        executionService.submitTask(currentTask);
    }

    public void pauseCrawling() {
        CalendarCrawlTask task = currentTask;
        if (task != null && task.pause()) {
            controller.onTaskPaused("Paused");
            controller.appendLog("Task Paused");
        }
    }

    public void resumeCrawling() {
        CalendarCrawlTask task = currentTask;
        if (task != null && task.resume()) {
            controller.onTaskResumed("Running...");
            controller.appendLog("Task Resumed");
        }
    }

    public void stopCrawling() {
        CalendarCrawlTask task = currentTask;
        if (task != null && task.cancel()) {
            controller.onTaskStopping("Stopping...");
        }
    }

    public void onTaskFinished() {
        currentTask = null;
    }
}
