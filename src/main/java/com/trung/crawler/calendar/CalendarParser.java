package com.trung.crawler.calendar;

import com.trung.crawler.core.Parser;
import com.trung.exception.CalendarCrawlerException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class CalendarParser implements Parser<CalendarLinkNode> {
    private static final Logger logger = LoggerFactory.getLogger(CalendarParser.class);

    @Override
    public List<CalendarLinkNode> parse(String html) {
        if (html == null || html.isBlank()) {
            throw new CalendarCrawlerException("Calendar HTML content is empty.");
        }

        Document doc = Jsoup.parse(html);
        Element calendarTable = doc.selectFirst(CalendarSelectors.TABLE);
        if (calendarTable == null) {
            throw new CalendarCrawlerException(
                    "Calendar table (" + CalendarSelectors.TABLE + ") not found in HTML."
            );
        }

        Elements linkElements = calendarTable.select(CalendarSelectors.RACE_LINK);
        logger.debug("Found {} race link elements in calendar table.", linkElements.size());

        List<CalendarLinkNode> linkNodes = new ArrayList<>();
        for (Element linkElement : linkElements) {
            String href = linkElement.attr("href");
            if (href == null || href.isBlank()) {
                logger.warn("Skipped race link due to missing href attribute.");
                continue;
            }

            Element jyoSpan = linkElement.selectFirst(CalendarSelectors.JYO_NAME);
            String jyoName = jyoSpan != null ? jyoSpan.text().trim() : "";

            linkNodes.add(new CalendarLinkNode(href, jyoName));
        }

        return linkNodes;
    }
}
