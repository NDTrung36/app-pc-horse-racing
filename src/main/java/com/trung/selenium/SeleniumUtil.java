package com.trung.selenium;

import com.trung.exception.SeleniumException;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

//Các thao tác tiện ích như: click an toàn, lấy text, scroll
public class SeleniumUtil {
    private final WebDriver driver;
    private final WaitUtil waitUtil;

    public SeleniumUtil(WebDriver driver, WaitUtil waitUtil) {
        this.driver = driver;
        this.waitUtil = waitUtil;
    }

    public void safeClick(By locator) {
        try {
            WebElement element = waitUtil.waitClickable(locator);
            element.click();
        } catch (Exception e) {
            throw new SeleniumException("Failed to click element: " + locator, e);
        }
    }

    public String safeGetText(By locator) {
        try {
            WebElement element = waitUtil.waitVisible(locator);
            return element.getText();
        } catch (Exception e) {
            throw new SeleniumException("Failed to get text from element: " + locator, e);
        }
    }

    public String safeGetAttribute(By locator, String attribute) {
        try {
            WebElement element = waitUtil.waitPresence(locator);
            return element.getAttribute(attribute);
        } catch (Exception e) {
            throw new SeleniumException("Failed to get attribute '" + attribute + "' from element: " + locator, e);
        }
    }

    public void scrollToElement(By locator) {
        try {
            WebElement element = waitUtil.waitPresence(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        } catch (Exception e) {
            throw new SeleniumException("Failed to scroll to element: " + locator, e);
        }
    }

    public void scrollToBottom() {
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
        } catch (Exception e) {
            throw new SeleniumException("Failed to scroll to bottom", e);
        }
    }
}
