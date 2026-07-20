package com.trung.manager;

import com.trung.controller.MainController;
import com.trung.service.TaskExecutionService;
import com.trung.task.FakeCrawlTask;

public class CrawlManager {
    private final MainController controller;
    private final TaskExecutionService executionService;
    private FakeCrawlTask currentTask;

    public CrawlManager(MainController controller) {
        this.controller = controller;
        this.executionService = new TaskExecutionService();
    }

    public void startCrawling(String year, String month) {
        currentTask = new FakeCrawlTask(year, month, controller);
        executionService.submitTask(currentTask);
    }

    public void stopCrawling() {
        if (currentTask != null) {
            currentTask.cancel();
        }
    }
}
