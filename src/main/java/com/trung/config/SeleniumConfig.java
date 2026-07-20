package com.trung.config;

import org.openqa.selenium.chrome.ChromeOptions;
import java.time.Duration;

public class SeleniumConfig {
    private final boolean headless;
    private final long pageLoadTimeoutSeconds;

    public SeleniumConfig() {
        this(false, 30);
    }

    public SeleniumConfig(boolean headless, long pageLoadTimeoutSeconds) {
        this.headless = headless;
        this.pageLoadTimeoutSeconds = pageLoadTimeoutSeconds;
    }

    public ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        
        // Disable automation banner
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        
        // Maximize window
        options.addArguments("--start-maximized");
        
        // Headless configurable
        if (headless) {
            options.addArguments("--headless=new");
        }
        
        return options;
    }

    public Duration getPageLoadTimeout() {
        return Duration.ofSeconds(pageLoadTimeoutSeconds);
    }

    public Duration getImplicitWait() {
        return Duration.ZERO; // implicitWait = 0
    }
}
