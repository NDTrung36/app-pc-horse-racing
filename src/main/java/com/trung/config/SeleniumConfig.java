package com.trung.config;

import org.openqa.selenium.chrome.ChromeOptions;
import java.time.Duration;

//Cấu hình ChromeOptions, timeout, headless
public class SeleniumConfig {
    private final boolean headless;
    private final long pageLoadTimeoutSeconds;

    public SeleniumConfig() {
        this(false, 60);
    }

    public SeleniumConfig(boolean headless, long pageLoadTimeoutSeconds) {
        this.headless = headless;
        this.pageLoadTimeoutSeconds = pageLoadTimeoutSeconds;
    }

    public ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        
        // Disable automation banner
        // Tắt dòng chữ
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        //Tắt extension
        options.setExperimentalOption("useAutomationExtension", false);
        
        // Maximize window
        options.addArguments("--start-maximized");
        
        // Headless configurable
        if (headless) {
            //Chỉ kích hoạt chế độ chạy ngầm (Headless) khi biến headless được truyền vào là true.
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
