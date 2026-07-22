package com.trung.crawler.race_list;

import com.trung.crawler.core.Mapper;
import com.trung.exception.RaceListCrawlerException;
import com.trung.model.RaceSummaryInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RaceListMapper implements Mapper<RaceSummaryNode, RaceSummaryInfo> {
    private static final Logger logger = LoggerFactory.getLogger(RaceListMapper.class);
    private static final Pattern DISTANCE_PATTERN = Pattern.compile("(\\d+)");

    @Override
    public RaceSummaryInfo map(RaceSummaryNode source) {
        if (source == null || isBlank(source.getRaceId()) || isBlank(source.getRaceUrl())) {
            logger.warn("Skipping null or incomplete race summary node.");
            return null;
        }

        Integer distanceMeters = parseDistanceMeters(source.getDistanceText());
        String surfaceType = normalizeSurfaceType(source.getSurfaceText());

        return new RaceSummaryInfo(
                source.getRaceId(),
                source.getRaceUrl(),
                source.getRaceNumber(),
                source.getRaceName(),
                source.getRawTitle(),
                source.getStartTime(),
                source.getDistanceText(),
                distanceMeters,
                surfaceType,
                source.getVenueName(),
                source.getVenueCode(),
                source.getWeatherText(),
                source.getTrackConditionText()
        );
    }

    private Integer parseDistanceMeters(String distanceText) {
        if (isBlank(distanceText)) {
            return null;
        }

        Matcher matcher = DISTANCE_PATTERN.matcher(distanceText);
        if (!matcher.find()) {
            logger.warn("Unable to parse distance meters from text: {}", distanceText);
            return null;
        }

        try {
            return Integer.valueOf(matcher.group(1));
        } catch (NumberFormatException e) {
            throw new RaceListCrawlerException("Failed to parse distance meters from text: " + distanceText, e);
        }
    }

    private String normalizeSurfaceType(String surfaceText) {
        if (isBlank(surfaceText)) {
            return null;
        }

        String normalized = surfaceText.trim().toLowerCase();
        if (normalized.contains("dart")) {
            return "Dirt";
        }
        if (normalized.contains("shiba")) {
            return "Turf";
        }
        if (normalized.contains("jump")) {
            return "Jump";
        }
        return surfaceText.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
