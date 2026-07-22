package com.trung.crawler.calendar;

import com.trung.crawler.core.Mapper;
import com.trung.model.RaceListInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URISyntaxException;

public class CalendarMapper implements Mapper<CalendarLinkNode, RaceListInfo> {
    private static final Logger logger = LoggerFactory.getLogger(CalendarMapper.class);
    private static final String BASE_URL = "https://nar.netkeiba.com";

    public static final String NIGHT_RACE_SYMBOL = "\u2606";  // ☆
    public static final String GRADED_RACE_SYMBOL = "\uFF17"; // Ｇ

    @Override
    public RaceListInfo map(CalendarLinkNode node) {
        if (node == null || node.getRawHref() == null || node.getRawHref().isBlank()) {
            logger.warn("Skipping null or empty link node.");
            return null;
        }

        String absoluteUrl = resolveUrl(node.getRawHref());
        String kaisaiDate = getQueryParam(absoluteUrl, "kaisai_date");
        String kaisaiId = getQueryParam(absoluteUrl, "kaisai_id");

        if (kaisaiDate == null || kaisaiDate.isBlank() || kaisaiId == null || kaisaiId.isBlank()) {
            logger.warn("Skipping node with missing query parameters (kaisai_date or kaisai_id). URL: {}", absoluteUrl);
            return null;
        }

        String racetrackName = node.getJyoName() != null ? node.getJyoName() : "";

        String parentText = node.getParentText() != null ? node.getParentText() : "";
        String elementText = node.getElementText() != null ? node.getElementText() : "";

        boolean nightRace = parentText.contains(NIGHT_RACE_SYMBOL) || elementText.contains(NIGHT_RACE_SYMBOL);
        boolean gradedRace = parentText.contains(GRADED_RACE_SYMBOL) || elementText.contains(GRADED_RACE_SYMBOL);

        return new RaceListInfo(
                absoluteUrl,
                kaisaiDate,
                kaisaiId,
                racetrackName,
                nightRace,
                gradedRace
        );
    }

    public String resolveUrl(String url) {
        if (url == null) return BASE_URL;
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        if (url.startsWith("../")) {
            return BASE_URL + "/" + url.substring(3);
        }
        if (url.startsWith("/")) {
            return BASE_URL + url;
        }
        return BASE_URL + "/" + url;
    }

    public String getQueryParam(String url, String paramName) {
        try {
            URI uri = new URI(url);
            String query = uri.getQuery();
            if (query == null) return null;
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                if (idx > 0 && pair.substring(0, idx).equals(paramName)) {
                    return pair.substring(idx + 1);
                }
            }
        } catch (URISyntaxException e) {
            logger.warn("Failed to parse URI: {}. Error: {}", url, e.getMessage());
        }
        return null;
    }
}
