package com.trung.selenium;

import com.trung.exception.SeleniumException;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SeleniumHtmlProviderTest {

    @Test
    void getHtml_ReturnsPageSource_WhenPageLoadsSuccessfully() {
        WebDriver driver = newDriverStub(
                "https://nar.netkeiba.com/top/calendar.html",
                "<html><body>ok</body></html>"
        );
        BrowserManager browserManager = new BrowserManager(driver);
        WaitUtil waitUtil = new NoOpWaitUtil(driver);
        SeleniumHtmlProvider provider = new SeleniumHtmlProvider(
                driver,
                browserManager,
                waitUtil,
                By.cssSelector("table.Calendar_Table")
        );

        String html = provider.getHtml("https://nar.netkeiba.com/top/calendar.html");

        assertEquals("<html><body>ok</body></html>", html);
    }

    @Test
    void getHtml_RedirectDetected_ThrowsException() {
        WebDriver driver = newDriverStub(
                "https://nar.netkeiba.com/maintenance.html",
                "<html><body>maintenance</body></html>"
        );
        BrowserManager browserManager = new BrowserManager(driver);
        WaitUtil waitUtil = new NoOpWaitUtil(driver);
        SeleniumHtmlProvider provider = new SeleniumHtmlProvider(
                driver,
                browserManager,
                waitUtil,
                By.cssSelector("table.Calendar_Table")
        );

        assertThrows(SeleniumException.class, () -> provider.getHtml("https://nar.netkeiba.com/top/calendar.html"));
    }

    private static WebDriver newDriverStub(String currentUrl, String pageSource) {
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                return switch (method.getName()) {
                    case "get" -> null;
                    case "getCurrentUrl" -> currentUrl;
                    case "getPageSource" -> pageSource;
                    case "close", "quit" -> null;
                    case "toString" -> "WebDriverStub";
                    default -> defaultValue(method.getReturnType());
                };
            }
        };

        return (WebDriver) Proxy.newProxyInstance(
                SeleniumHtmlProviderTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class},
                handler
        );
    }

    private static Object defaultValue(Class<?> returnType) {
        if (!returnType.isPrimitive()) {
            return null;
        }
        if (returnType == boolean.class) return false;
        if (returnType == byte.class) return (byte) 0;
        if (returnType == short.class) return (short) 0;
        if (returnType == int.class) return 0;
        if (returnType == long.class) return 0L;
        if (returnType == float.class) return 0f;
        if (returnType == double.class) return 0d;
        if (returnType == char.class) return '\0';
        return null;
    }

    private static final class NoOpWaitUtil extends WaitUtil {
        private NoOpWaitUtil(WebDriver driver) {
            super(driver);
        }

        @Override
        public void waitDocumentReady() {
        }

        @Override
        public WebElement waitPresence(By locator) {
            return null;
        }
    }
}
