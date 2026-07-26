package com.trung.task;

public interface CrawlTaskListener {
    void updateStatus(String status);
    void updateProgress(double progress);
    void appendLog(String message);
    void onTaskCompleted();
}
