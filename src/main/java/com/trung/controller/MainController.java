package com.trung.controller;

import com.trung.manager.CrawlManager;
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
    @FXML private Button stopBtn;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private TextArea logArea;

    private CrawlManager crawlManager;

    @FXML
    public void initialize() {
        crawlManager = new CrawlManager(this);
        stopBtn.setDisable(true);
        progressBar.setProgress(0.0);
    }

    @FXML
    protected void onStartClick() {
        startBtn.setDisable(true);
        stopBtn.setDisable(false);
        statusLabel.setText("Starting...");
        logArea.clear();
        progressBar.setProgress(0.0);
        
        String year = yearField.getText();
        String month = monthField.getText();
        crawlManager.startCrawling(year, month);
    }

    @FXML
    protected void onStopClick() {
        crawlManager.stopCrawling();
        updateStatus("Stopped");
        stopBtn.setDisable(true);
        startBtn.setDisable(false);
    }

    public void updateProgress(double progress) {
        Platform.runLater(() -> progressBar.setProgress(progress));
    }

    public void updateStatus(String status) {
        Platform.runLater(() -> statusLabel.setText(status));
    }

    public void appendLog(String message) {
        Platform.runLater(() -> logArea.appendText(message + "\n"));
    }
    
    public void onTaskCompleted() {
        Platform.runLater(() -> {
            updateStatus("Completed");
            stopBtn.setDisable(true);
            startBtn.setDisable(false);
        });
    }
}
