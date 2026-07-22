package com.trung.controller;

import com.trung.manager.CrawlManager;
import com.trung.task.CrawlState;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class MainController {
    @FXML private TextField yearField;
    @FXML private TextField monthField;
    @FXML private Button startBtn;
    @FXML private Button pauseBtn;
    @FXML private Button resumeBtn;
    @FXML private Button stopBtn;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private TextArea logArea;

    private CrawlManager crawlManager;
    private volatile CrawlState currentState = CrawlState.IDLE;

    @FXML
    public void initialize() {
        crawlManager = new CrawlManager(this);
        progressBar.setProgress(0.0);
        logArea.setWrapText(false);
        applyState(CrawlState.IDLE, "Idle");
    }

    @FXML
    protected void onStartClick() {
        logArea.clear();
        progressBar.setProgress(0.0);

        String year = yearField.getText();
        String month = monthField.getText();
        crawlManager.startCrawling(year, month);
    }

    @FXML
    protected void onPauseClick() {
        crawlManager.pauseCrawling();
    }

    @FXML
    protected void onResumeClick() {
        crawlManager.resumeCrawling();
    }

    @FXML
    protected void onStopClick() {
        crawlManager.stopCrawling();
    }

    public void updateProgress(double progress) {
        runOnFxThread(() -> progressBar.setProgress(clampProgress(progress)));
    }

    public void updateStatus(String status) {
        runOnFxThread(() -> statusLabel.setText(status));
    }

    public void appendLog(String message) {
        runOnFxThread(() -> {
            logArea.appendText(message + System.lineSeparator());
            logArea.positionCaret(logArea.getLength());
        });
    }

    public void onTaskStarted(String message) {
        updateTaskUi(CrawlState.RUNNING, message);
    }

    public void onTaskPaused(String message) {
        updateTaskUi(CrawlState.PAUSED, message);
    }

    public void onTaskResumed(String message) {
        updateTaskUi(CrawlState.RUNNING, message);
    }

    public void onTaskStopping(String message) {
        runOnFxThread(() -> {
            statusLabel.setText(message);
            startBtn.setDisable(true);
            pauseBtn.setDisable(true);
            resumeBtn.setDisable(true);
            stopBtn.setDisable(true);
        });
    }

    public void onTaskFinished(CrawlState finalState, String message) {
        runOnFxThread(() -> {
            applyState(finalState, message);
            crawlManager.onTaskFinished();
        });
    }

    public void onTaskCompleted() {
        onTaskFinished(CrawlState.COMPLETED, "Completed");
    }

    public void onTaskFailed(String message) {
        onTaskFinished(CrawlState.ERROR, message == null || message.isBlank() ? "Error" : message);
    }

    private void updateTaskUi(CrawlState state, String message) {
        runOnFxThread(() -> applyState(state, message));
    }

    private void applyState(CrawlState state, String message) {
        currentState = state;
        statusLabel.setText(resolveStatusText(state, message));

        switch (state) {
            case RUNNING -> {
                startBtn.setDisable(true);
                pauseBtn.setDisable(false);
                resumeBtn.setDisable(true);
                stopBtn.setDisable(false);
            }
            case PAUSED -> {
                startBtn.setDisable(true);
                pauseBtn.setDisable(true);
                resumeBtn.setDisable(false);
                stopBtn.setDisable(false);
            }
            default -> {
                startBtn.setDisable(false);
                pauseBtn.setDisable(true);
                resumeBtn.setDisable(true);
                stopBtn.setDisable(true);
            }
        }
    }

    private String resolveStatusText(CrawlState state, String message) {
        if (message != null && !message.isBlank()) {
            return message;
        }

        return switch (state) {
            case RUNNING -> "Running...";
            case PAUSED -> "Paused";
            case STOPPED -> "Stopped";
            case COMPLETED -> "Completed";
            case ERROR -> "Error";
            case IDLE -> "Idle";
        };
    }

    private double clampProgress(double progress) {
        if (progress < 0.0) {
            return 0.0;
        }
        if (progress > 1.0) {
            return 1.0;
        }
        return progress;
    }

    private void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }
        Platform.runLater(action);
    }
}
