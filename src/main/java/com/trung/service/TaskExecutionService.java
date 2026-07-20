package com.trung.service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.trung.config.AppConfig;

public class TaskExecutionService {
    private final ExecutorService executorService;

    public TaskExecutionService() {
        this.executorService = Executors.newFixedThreadPool(AppConfig.THREAD_POOL_SIZE);
    }

    public void submitTask(Runnable task) {
        executorService.submit(task);
    }
    
    public void shutdown() {
        executorService.shutdownNow();
    }
}
