package com.trung.crawler.calendar;

import com.trung.crawler.core.Parser;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;


// implements Parser<CalendarLinkNode>.
// Dùng thư viện Jsoup đọc HTML và các Selector từ CalendarSelectors để rút ra danh sách List<CalendarLinkNode>
public class CalendarParser implements Parser<CalendarLinkNode> {
    private static final Logger logger = LoggerFactory.getLogger(CalendarParser.class);

    @Override
    public List<CalendarLinkNode> parse(String html) {
        if (html == null || html.isBlank()) {
            logger.warn("Received empty or null HTML content for parsing.");
            return new ArrayList<>();
        }

        Document doc = Jsoup.parse(html);
        Element calendarTable = doc.selectFirst(CalendarSelectors.TABLE);
        if (calendarTable == null) {
            logger.warn("Calendar table ({}) not found in HTML. Page may be under maintenance or structure changed.", CalendarSelectors.TABLE);
            return new ArrayList<>();
        }

        Elements linkElements = doc.select(CalendarSelectors.RACE_LINK);
        logger.info("Found {} race link elements in calendar table.", linkElements.size());

        List<CalendarLinkNode> linkNodes = new ArrayList<>();
        for (int i = 0; i < linkElements.size(); i++) {
            Element linkElement = linkElements.get(i);
            try {
                String href = linkElement.attr("href");
                if (href == null || href.isBlank()) {
                    logger.warn("Skipped race link at index {} due to missing or empty href attribute.", i);
                    continue;
                }

                Element jyoSpan = linkElement.selectFirst(CalendarSelectors.JYO_NAME);
                String jyoName = jyoSpan != null ? jyoSpan.text().trim() : "";

                Element parentTd = linkElement.parent();
                String parentText = parentTd != null ? parentTd.text() : "";
                String elementText = linkElement.text();

                linkNodes.add(new CalendarLinkNode(href, jyoName, parentText, elementText));
            } catch (Exception e) {
                logger.warn("Error parsing race link element at index {}: {}.", i, e.getMessage());
            }
        }

        return linkNodes;
    }
}
