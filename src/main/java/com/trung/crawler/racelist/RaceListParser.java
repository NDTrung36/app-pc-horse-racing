package com.trung.crawler.racelist;

import com.trung.crawler.core.Parser;
import com.trung.exception.ParseException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class RaceListParser implements Parser<RaceLinkNode> {
    private static final Logger logger = LoggerFactory.getLogger(RaceListParser.class);

    @Override
    public List<RaceLinkNode> parse(String html) {
        if (html == null || html.isBlank()) {
            throw new ParseException("Race List HTML content is empty.");
        }

        Document doc = Jsoup.parse(html);
        Element container = doc.selectFirst(RaceListSelectors.TABLE);
        if (container == null) {
            throw new ParseException("Race List container (" + RaceListSelectors.TABLE + ") not found in HTML.");
        }

        Elements linkElements = container.select(RaceListSelectors.RACE_LINK);
        logger.debug("Found {} race link elements in race list container.", linkElements.size());

        List<RaceLinkNode> linkNodes = new ArrayList<>();
        for (Element linkElement : linkElements) {
            String href = linkElement.attr("href");
            if (href == null || href.isBlank()) {
                logger.warn("Skipped race link due to missing href attribute.");
                continue;
            }

            Element nameSpan = linkElement.selectFirst(RaceListSelectors.RACE_NAME);
            String raceName = nameSpan != null ? nameSpan.text().trim() : "";

            linkNodes.add(new RaceLinkNode(href, raceName));
        }

        return linkNodes;
    }
}
