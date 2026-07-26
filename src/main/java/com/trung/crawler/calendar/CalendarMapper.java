package com.trung.crawler.calendar;

import com.trung.crawler.common.UrlPathExtractor;
import com.trung.crawler.common.UrlResolver;
import com.trung.crawler.core.Mapper;
import com.trung.model.RaceListInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CalendarMapper implements Mapper<CalendarLinkNode, RaceListInfo> {
    private static final Logger logger = LoggerFactory.getLogger(CalendarMapper.class);
    private static final String BASE_URL = "https://nar.netkeiba.com/";

    @Override
    public RaceListInfo map(CalendarLinkNode node) {
        if (node == null || node.getRawHref() == null || node.getRawHref().isBlank()) {
            logger.warn("Skipping null or empty link node.");
            return null;
        }

        String absoluteUrl = UrlResolver.resolve(BASE_URL, node.getRawHref());
        String kaisaiId = UrlPathExtractor.extractQueryParam(absoluteUrl, "kaisai_id");

        if (kaisaiId == null || kaisaiId.isBlank()) {
            logger.warn("Skipping node with missing query parameter (kaisai_id). URL: {}", absoluteUrl);
            return null;
        }

        String racetrackName = node.getJyoName() != null ? node.getJyoName() : "";

        return new RaceListInfo(absoluteUrl, kaisaiId, racetrackName);
    }
}
