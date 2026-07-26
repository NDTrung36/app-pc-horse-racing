package com.trung.task;

import com.trung.crawler.calendar.CalendarCrawler;
import com.trung.crawler.calendar.CalendarLinkNode;
import com.trung.crawler.calendar.CalendarMapper;
import com.trung.crawler.calendar.CalendarParser;
import com.trung.crawler.calendar.CalendarUrlBuilder;
import com.trung.crawler.core.HtmlProvider;
import com.trung.crawler.core.Mapper;
import com.trung.crawler.core.Parser;
import com.trung.model.RaceListInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CalendarCrawlTaskTest {

    private TestCrawlTaskListener listener;

    @BeforeEach
    void setUp() {
        listener = new TestCrawlTaskListener();
    }

    @Test
    void run_InvalidYearOrMonth_UpdatesStatusFailedAndCompletes() {
        CalendarCrawler stubCrawler = createStubCrawler(List.of());
        AtomicInteger quitCount = new AtomicInteger(0);
        WebDriver mockDriver = createMockDriver(quitCount);

        CalendarCrawlTask task = new CalendarCrawlTask(stubCrawler, mockDriver, "invalid", "5", listener);
        task.run();

        assertEquals("Failed", listener.status);
        assertTrue(listener.logs.contains("Invalid year or month format."));
        assertTrue(listener.taskCompletedCalled);
        assertEquals(0, quitCount.get(), "Driver quit should not be called when validation fails before driver execution.");
    }

    @Test
    void run_ValidInput_ExecutesTaskLifecycleAndLogsResults() {
        RaceListInfo info = new RaceListInfo("https://example.com/race_list", "2024050101", "Tokyo");
        CalendarCrawler stubCrawler = createStubCrawler(List.of(info));
        AtomicInteger quitCount = new AtomicInteger(0);
        WebDriver mockDriver = createMockDriver(quitCount);

        CalendarCrawlTask task = new CalendarCrawlTask(stubCrawler, mockDriver, "2024", "5", listener);
        task.run();

        assertEquals("Completed", listener.status);
        assertEquals(1.0, listener.progress);
        assertTrue(listener.logs.contains("Found 1 Race List"));
        assertTrue(listener.logs.contains("2024050101"));
        assertTrue(listener.logs.contains("Tokyo"));
        assertTrue(listener.logs.contains("https://example.com/race_list"));
        assertEquals(1, quitCount.get(), "Driver quit must be called exactly once upon task completion.");
        assertTrue(listener.taskCompletedCalled);
    }

    @Test
    void run_ExceptionOccurs_LogsErrorAndUpdatesStatus() {
        HtmlProvider dummyProvider = url -> "";
        CalendarUrlBuilder dummyUrlBuilder = new CalendarUrlBuilder();
        Parser<CalendarLinkNode> dummyParser = html -> List.of();
        Mapper<CalendarLinkNode, RaceListInfo> dummyMapper = node -> null;

        CalendarCrawler throwingCrawler = new CalendarCrawler(dummyProvider, dummyUrlBuilder, dummyParser, dummyMapper) {
            @Override
            public List<RaceListInfo> crawl(int year, int month) {
                throw new RuntimeException("Crawler network failure");
            }
        };
        AtomicInteger quitCount = new AtomicInteger(0);
        WebDriver mockDriver = createMockDriver(quitCount);

        CalendarCrawlTask task = new CalendarCrawlTask(throwingCrawler, mockDriver, "2024", "5", listener);
        task.run();

        assertEquals("Error", listener.status);
        assertTrue(listener.logs.contains("Error: Crawler network failure"));
        assertEquals(1, quitCount.get(), "Driver quit must be called exactly once in finally block when exception occurs.");
        assertTrue(listener.taskCompletedCalled);
    }

    @Test
    void cancel_TriggersSingleDriverQuitAndDoesNotDuplicateOnFinally() {
        CalendarCrawler stubCrawler = createStubCrawler(List.of());
        AtomicInteger quitCount = new AtomicInteger(0);
        WebDriver mockDriver = createMockDriver(quitCount);

        CalendarCrawlTask task = new CalendarCrawlTask(stubCrawler, mockDriver, "2024", "5", listener);
        
        // Cancel first
        task.cancel();
        assertEquals(1, quitCount.get(), "Driver quit called on cancel.");

        // Run completes (or drops through finally)
        task.run();
        assertEquals(1, quitCount.get(), "Driver quit must NOT be duplicated during finally execution after cancellation.");
    }

    private CalendarCrawler createStubCrawler(List<RaceListInfo> result) {
        HtmlProvider dummyProvider = url -> "";
        CalendarUrlBuilder dummyUrlBuilder = new CalendarUrlBuilder();
        Parser<CalendarLinkNode> dummyParser = html -> List.of();
        Mapper<CalendarLinkNode, RaceListInfo> dummyMapper = node -> null;

        return new CalendarCrawler(dummyProvider, dummyUrlBuilder, dummyParser, dummyMapper) {
            @Override
            public List<RaceListInfo> crawl(int year, int month) {
                return result;
            }
        };
    }

    private WebDriver createMockDriver(AtomicInteger quitCount) {
        return (WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(),
                new Class<?>[]{WebDriver.class},
                (proxy, method, args) -> {
                    if ("quit".equals(method.getName())) {
                        quitCount.incrementAndGet();
                    }
                    return null;
                }
        );
    }

    private static class TestCrawlTaskListener implements CrawlTaskListener {
        String status;
        double progress;
        List<String> logs = new ArrayList<>();
        boolean taskCompletedCalled = false;

        @Override
        public void updateStatus(String status) {
            this.status = status;
        }

        @Override
        public void updateProgress(double progress) {
            this.progress = progress;
        }

        @Override
        public void appendLog(String message) {
            logs.add(message);
        }

        @Override
        public void onTaskCompleted() {
            this.taskCompletedCalled = true;
        }
    }
}
