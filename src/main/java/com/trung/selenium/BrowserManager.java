package com.trung.selenium;

import com.trung.exception.SeleniumException;
import org.openqa.selenium.WebDriver;

//Quản lý vòng đời trình duyệt: (open, quit, currentUrl)
public class BrowserManager {
    private final WebDriver driver;

    public BrowserManager(WebDriver driver) {
        if (driver == null) {
            throw new SeleniumException("WebDriver cannot be null");
        }
        this.driver = driver;
    }

    public void open(String url) {
        try {
            driver.get(url);
        } catch (Exception e) {
            throw new SeleniumException("Failed to open URL: " + url, e);
        }
    }

    public void close() {
        try {
            driver.close();
        } catch (Exception e) {
            throw new SeleniumException("Failed to close browser window", e);
        }
    }

    public void quit() {
        try {
            driver.quit();
        } catch (Exception e) {
            throw new SeleniumException("Failed to quit WebDriver", e);
        }
    }

    public String currentUrl() {
        try {
            return driver.getCurrentUrl();
        } catch (Exception e) {
            throw new SeleniumException("Failed to get current URL", e);
        }
    }

    public String getTitle() {
        try {
            return driver.getTitle();
        } catch (Exception e) {
            throw new SeleniumException("Failed to get page title", e);
        }
    }
}
