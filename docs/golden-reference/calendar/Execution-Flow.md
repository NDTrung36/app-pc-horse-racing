# Execution Flow — Calendar Module

---

## 1. Overview

This document details the complete end-to-end runtime execution flows of the `Calendar` module across three scenarios:
1. **Normal Execution Flow**
2. **Error Flow**
3. **Cancellation Flow**

---

## 2. Normal Execution Flow

```
User (Clicks "Start")
 │
 ▼
MainController.onStartClick()
 │
 ├── String year = yearField.getText()
 ├── String month = monthField.getText()
 └── crawlManager.startCrawling(year, month)
      │
      ▼
CrawlManager.startCrawling()
 │
 ├── WebDriver driver = calendarCrawlerFactory.createDriver()
 ├── CalendarCrawler crawler = calendarCrawlerFactory.createCalendarCrawler(driver)
 ├── CalendarCrawlTask task = new CalendarCrawlTask(crawler, driver, year, month, listener)
 └── executionService.submitTask(task)
      │
      ▼
TaskExecutionService (Worker Thread)
 │
 └── CalendarCrawlTask.run()
      │
      ├── 1. Validate year/month inputs (parse Integer)
      ├── 2. listener.updateStatus("Running...") & listener.updateProgress(0.1)
      ├── 3. listener.appendLog("Starting Calendar Crawl...")
      ├── 4. listener.appendLog("Opening Chrome...") & listener.updateProgress(0.3)
      ├── 5. listener.appendLog("Opening Calendar...") -> "Waiting document ready..." -> "Parsing HTML..."
      │
      ├── 6. crawler.crawl(year, month)
      │      │
      │      ├── CalendarUrlBuilder.buildUrl(year, month) -> "https://nar.netkeiba.com/top/calendar.html?year=2024&month=5"
      │      ├── SeleniumHtmlProvider.getHtml(url) -> Selenium opens browser, waits readiness, extracts page source
      │      ├── CalendarParser.parse(html) -> Jsoup parses DOM, selects table, returns List<CalendarLinkNode>
      │      ├── CalendarMapper.map(node) -> for each node, resolves URL via UrlResolver & extracts kaisai_id via UrlPathExtractor -> List<RaceListInfo>
      │      └── BaseListCrawler.buildResult() -> deduplicates mapped items via LinkedHashSet
      │
      ├── 7. listener.updateProgress(0.9)
      ├── 8. listener.appendLog("Found X Race List") & logs kaisaiId, racetrackName, raceListUrl
      ├── 9. listener.updateProgress(1.0) & listener.updateStatus("Completed")
      │
      └── finally
             ├── closeDriver() -> driverClosed.compareAndSet(false, true) -> driver.quit()
             └── listener.onTaskCompleted() -> UI enables Start button, disables Stop button
```

---

## 3. Error Handling Flow

If an exception occurs at any point during task execution:

```
CalendarCrawlTask.run()
 │
 ├── Case A: NumberFormatException (Invalid year or month format)
 │    ├── listener.appendLog("Invalid year or month format.")
 │    ├── listener.updateStatus("Failed")
 │    ├── closeDriver() (No-op if driver was not created)
 │    └── listener.onTaskCompleted()
 │
 └── Case B: Runtime Exception during crawl (Network failure, missing table, timeout)
      │
      ├── try-catch block catches Exception
      │    ├── if (!running) -> listener.appendLog("Task was cancelled."); listener.updateStatus("Stopped")
      │    └── else ----------> listener.appendLog("Error: " + e.getMessage()); listener.updateStatus("Error")
      │
      └── finally block
           ├── closeDriver() -> driverClosed.compareAndSet(false, true) -> driver.quit()
           └── listener.onTaskCompleted() -> UI controls reset to ready state
```

---

## 4. Cancellation Flow

When a user clicks "Stop" while a crawl is in progress:

```
User (Clicks "Stop")
 │
 ▼
MainController.onStopClick()
 │
 ├── crawlManager.stopCrawling()
 └── listener.updateStatus("Stopped")
      │
      ▼
CrawlManager.stopCrawling()
 │
 └── currentTask.cancel()
      │
      ▼
CalendarCrawlTask.cancel()
 │
 ├── 1. this.running = false (Signals loop checkpoints to abort)
 └── 2. closeDriver() -> driverClosed.compareAndSet(false, true) -> driver.quit()
         │
         ▼
Worker Thread executing CalendarCrawlTask.run()
 │
 ├── Aborts at next checkpoint `if (!running) return;` or handles Selenium driver termination exception
 └── Enters `finally` block
      ├── closeDriver() -> compareAndSet(false, true) returns FALSE (Driver already quit by cancel) -> No duplicate quit
      └── listener.onTaskCompleted() -> Resets UI buttons cleanly
```
