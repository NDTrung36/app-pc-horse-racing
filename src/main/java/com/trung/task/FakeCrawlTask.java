package com.trung.task;

import com.trung.controller.MainController;

public class FakeCrawlTask implements Runnable {
    private final String year;
    private final String month;
    private final MainController controller;
    private volatile boolean running = true;

    public FakeCrawlTask(String year, String month, MainController controller) {
        this.year = year;
        this.month = month;
        this.controller = controller;
    }

    @Override
    public void run() {
        controller.updateStatus("Running task for " + month + "/" + year);
        int totalSeconds = 10;

        for (int i = 1; i <= totalSeconds; i++) {
            if (!running) {
                controller.appendLog("Task was cancelled.");
                return;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                controller.appendLog("Task interrupted.");
                return;
            }

            double progress = (double) i / totalSeconds;
            controller.updateProgress(progress);
            controller.appendLog("Crawled data for second " + i + "...");
        }

        if (running) {
            controller.onTaskCompleted();
        }
    }

    public void cancel() {
        this.running = false;
    }
}
