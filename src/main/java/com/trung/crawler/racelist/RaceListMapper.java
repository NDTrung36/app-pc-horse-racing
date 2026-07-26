package com.trung.crawler.racelist;

import com.trung.crawler.common.UrlPathExtractor;
import com.trung.crawler.common.UrlResolver;
import com.trung.crawler.core.Mapper;
import com.trung.model.RaceInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RaceListMapper implements Mapper<RaceLinkNode, RaceInfo> {
    private static final Logger logger = LoggerFactory.getLogger(RaceListMapper.class);
    private static final String BASE_URL = "https://nar.netkeiba.com/";

    @Override
    public RaceInfo map(RaceLinkNode node) {
        if (node == null || node.getRawHref() == null || node.getRawHref().isBlank()) {
            logger.warn("Skipping null or empty link node.");
            return null;
        }

        String absoluteUrl = UrlResolver.resolve(BASE_URL, node.getRawHref());
        String raceId = UrlPathExtractor.extractQueryParam(absoluteUrl, "race_id");

        if (raceId == null || raceId.isBlank()) {
            logger.warn("Skipping node with missing query parameter (race_id). URL: {}", absoluteUrl);
            return null;
        }

        String raceName = node.getRaceName() != null ? node.getRaceName() : "";

        return new RaceInfo(absoluteUrl, raceId, raceName);
    }
}
