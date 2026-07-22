package com.trung.factory;

import com.trung.config.SeleniumConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

//Khởi tạo và trả về WebDriver
public class DriverFactory {
    private final SeleniumConfig seleniumConfig;

    public DriverFactory(SeleniumConfig seleniumConfig) {
        this.seleniumConfig = seleniumConfig;
    }

    public WebDriver createDriver() {
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver(seleniumConfig.getChromeOptions());
        
        // Configure timeouts
        driver.manage().timeouts().pageLoadTimeout(seleniumConfig.getPageLoadTimeout());
        driver.manage().timeouts().implicitlyWait(seleniumConfig.getImplicitWait());
        
        return driver;
    }
}
