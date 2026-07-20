package com.trung;

import com.trung.config.SeleniumConfig;
import com.trung.factory.DriverFactory;
import com.trung.selenium.BrowserManager;
import org.openqa.selenium.WebDriver;

public class Demo {
    public static void main(String[] args) {
        System.out.println("Initializing Selenium base demo...");
        
        // Headless config
        SeleniumConfig config = new SeleniumConfig(true, 30);
        DriverFactory factory = new DriverFactory(config);
        
        WebDriver driver = factory.createDriver();
        BrowserManager manager = new BrowserManager(driver);
        
        try {
            System.out.println("Opening Google...");
            manager.open("https://www.google.com");
            
            System.out.println("Page Title: " + manager.getTitle());
            System.out.println("Current URL: " + manager.currentUrl());
        } catch (Exception e) {
            System.err.println("An error occurred during demo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.println("Quitting driver...");
            manager.quit();
        }
    }
}
