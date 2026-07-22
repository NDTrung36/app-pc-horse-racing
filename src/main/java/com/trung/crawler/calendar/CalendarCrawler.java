package com.trung.crawler.calendar;

import com.trung.crawler.core.BaseCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.CalendarCrawlerException;
import com.trung.model.RaceListInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.SeleniumHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

// Lớp này chịu trách nhiệm crawl dữ liệu lịch thi đấu theo `year` và `month`.
// Nó kế thừa `BaseCrawler` để dùng lại toàn bộ luồng xử lý chung:
// 1. xây dựng URL
// 2. lấy HTML
// 3. parse HTML
// 4. map dữ liệu sang `RaceListInfo`
public class CalendarCrawler extends BaseCrawler<CalendarLinkNode, RaceListInfo> {
    // Dùng để tạo URL từ năm và tháng
    private final CalendarUrlBuilder urlBuilder;

    // Constructor tiện lợi:
    // Tự tạo `CalendarMapper` mặc định nếu chưa truyền vào
    public CalendarCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                           CalendarUrlBuilder urlBuilder, CalendarParser parser) {
        this(driver, browserManager, waitUtil, urlBuilder, parser, new CalendarMapper());
    }

    // Constructor chính:
    // Tạo `HtmlProvider` dùng Selenium để lấy nội dung trang từ bảng lịch
    public CalendarCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                           CalendarUrlBuilder urlBuilder, CalendarParser parser, CalendarMapper mapper) {
        super(new SeleniumHtmlProvider(driver, browserManager, waitUtil, By.cssSelector(CalendarSelectors.TABLE)), parser, mapper);
        this.urlBuilder = urlBuilder;
    }

    // Constructor dùng khi đã có sẵn `HtmlProvider`
    // Hữu ích cho việc test hoặc tái sử dụng provider khác
    public CalendarCrawler(HtmlProvider htmlProvider, CalendarUrlBuilder urlBuilder,
                           CalendarParser parser, CalendarMapper mapper) {
        super(htmlProvider, parser, mapper);
        this.urlBuilder = urlBuilder;
    }

    // Crawl dữ liệu theo năm và tháng
    // - Build URL từ `year`, `month`
    // - Gọi `super.crawl(url)` để chạy quy trình crawl của lớp cha
    // - Nếu có lỗi bất thường, bọc lại bằng `CalendarCrawlerException`
    public List<RaceListInfo> crawl(int year, int month) {
        try {
            String url = urlBuilder.buildUrl(year, month);
            return super.crawl(url);
        } catch (CalendarCrawlerException e) {
            throw e;
        } catch (Exception e) {
            throw new CalendarCrawlerException("Failed to crawl calendar page for year: " + year + ", month: " + month, e);
        }
    }
}
