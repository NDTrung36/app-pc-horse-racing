package com.trung.manager;

import com.trung.controller.MainController;
import com.trung.service.TaskExecutionService;
import com.trung.task.CalendarCrawlTask;

public class CrawlManager {
    private final MainController controller;
    private final TaskExecutionService executionService;
    private CalendarCrawlTask currentTask;

    public CrawlManager(MainController controller) {
        this.controller = controller;
        this.executionService = new TaskExecutionService();
    }

    public void startCrawling(String year, String month) {
        currentTask = new CalendarCrawlTask(year, month, controller);
        executionService.submitTask(currentTask);
    }

    public void stopCrawling() {
        if (currentTask != null) {
            currentTask.cancel();
        }
    }
}
