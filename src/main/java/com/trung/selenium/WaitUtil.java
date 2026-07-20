package com.trung.selenium;

import com.trung.exception.SeleniumException;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WaitUtil {
    private final WebDriver driver;
    private final Duration defaultTimeout;

    public WaitUtil(WebDriver driver) {
        this(driver, Duration.ofSeconds(10));
    }

    public WaitUtil(WebDriver driver, Duration defaultTimeout) {
        this.driver = driver;
        this.defaultTimeout = defaultTimeout;
    }

    public WebElement waitVisible(By locator) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            throw new SeleniumException("Element was not visible: " + locator, e);
        }
    }

    public WebElement waitClickable(By locator) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (Exception e) {
            throw new SeleniumException("Element was not clickable: " + locator, e);
        }
    }

    public WebElement waitPresence(By locator) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, defaultTimeout);
            return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception e) {
            throw new SeleniumException("Element presence timeout: " + locator, e);
        }
    }
}
