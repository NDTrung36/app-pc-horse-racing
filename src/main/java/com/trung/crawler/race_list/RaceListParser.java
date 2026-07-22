package com.trung.crawler.race_list;

import com.trung.crawler.core.Parser;
import com.trung.exception.RaceListCrawlerException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RaceListParser implements Parser<RaceSummaryNode> {
    private static final Logger logger = LoggerFactory.getLogger(RaceListParser.class);
    private static final String RACE_ID_PATTERN = "^\\d{12}$";
    private static final Pattern RACE_ID_REGEX = Pattern.compile("race_id=(\\d{12})");
    private static final Pattern DISTANCE_PATTERN = Pattern.compile("(\\d+)");

    private String targetKaisaiId;

    public void setTargetKaisaiId(String targetKaisaiId) {
        this.targetKaisaiId = targetKaisaiId;
    }

    public String getTargetKaisaiId() {
        return targetKaisaiId;
    }

    public List<RaceSummaryNode> parse(String html, String targetKaisaiId) {
        setTargetKaisaiId(targetKaisaiId);
        return parse(html);
    }

    @Override
    public List<RaceSummaryNode> parse(String html) {
        if (html == null || html.isBlank()) {
            logger.warn("Received empty or null HTML content for parsing.");
            return new ArrayList<>();
        }

        Document doc = Jsoup.parse(html);
        Element bodyRoot = doc.selectFirst(RaceListSelectors.RACE_LIST_BODY);
        if (bodyRoot == null) {
            logger.warn("Race list body ({}) not found in HTML. Page may be under maintenance or structure changed.",
                    RaceListSelectors.RACE_LIST_BODY);
            dumpDebugHtml(html, targetKaisaiId);
            throw new RaceListCrawlerException("Race list body (" + RaceListSelectors.RACE_LIST_BODY + ") not found in HTML.");
        }

        Elements venueBlocks = bodyRoot.select(RaceListSelectors.VENUE_BLOCK);
        if (venueBlocks.isEmpty()) {
            logger.info("No race venue blocks found in race list HTML.");
            dumpDebugHtml(html, targetKaisaiId);
            return new ArrayList<>();
        }

        Element targetVenueBlock = findTargetVenueBlock(venueBlocks, targetKaisaiId);
        if (targetVenueBlock == null) {
            logger.info("Target venue block for kaisai_id '{}' not found in race list HTML.", targetKaisaiId);
            dumpDebugHtml(html, targetKaisaiId);
            return new ArrayList<>();
        }

        String venueName = extractVenueName(targetVenueBlock);
        String venueCode = extractVenueCode(targetVenueBlock);
        String weatherText = extractWeatherText(targetVenueBlock);
        String dirtTrackCondition = extractTrackCondition(targetVenueBlock, RaceListSelectors.DIRT_TRACK_CONDITION);
        String turfTrackCondition = extractTrackCondition(targetVenueBlock, RaceListSelectors.TURF_TRACK_CONDITION);

        Elements raceItems = targetVenueBlock.select(RaceListSelectors.RACE_ITEM);
        if (raceItems.isEmpty()) {
            dumpDebugHtml(html, targetKaisaiId);
            return new ArrayList<>();
        }

        List<RaceSummaryNode> nodes = new ArrayList<>();
        for (int itemIndex = 0; itemIndex < raceItems.size(); itemIndex++) {
            Element raceItem = raceItems.get(itemIndex);
            try {
                Optional<Element> linkOpt = resolveRaceLink(raceItem);
                if (linkOpt.isEmpty()) {
                    logger.warn("Race item #{} (kaisai_id: {}): No supported race link found. Candidates: {}",
                            itemIndex, targetKaisaiId, getCandidateHrefs(raceItem));
                    continue;
                }

                Element linkEl = linkOpt.get();
                String rawHref = linkEl.hasAttr("href") ? linkEl.attr("href") : "";
                String raceUrl = resolveUrl(rawHref);
                String raceId = extractRaceIdFromElement(linkEl, raceUrl);

                if (!isValidRaceId(raceId)) {
                    logger.warn("Skipped race item #{} (kaisai_id: {}) due to invalid race_id: '{}'. Raw href: '{}'",
                            itemIndex, targetKaisaiId, raceId, rawHref);
                    continue;
                }

                String raceNumber = extractText(raceItem.selectFirst(RaceListSelectors.RACE_NUMBER));
                String rawTitle = extractText(raceItem.selectFirst(RaceListSelectors.RACE_TITLE));
                String raceName = rawTitle;
                String startTime = extractText(raceItem.selectFirst(RaceListSelectors.START_TIME));

                Element surfaceElement = raceItem.selectFirst(RaceListSelectors.RACE_SURFACE);
                String surfaceText = surfaceElement != null ? surfaceElement.className() : "";
                String distanceText = extractDistanceText(surfaceElement);
                String trackConditionText = resolveTrackCondition(surfaceText, dirtTrackCondition, turfTrackCondition);

                nodes.add(new RaceSummaryNode(
                        rawHref,
                        raceUrl,
                        raceId,
                        raceNumber,
                        raceName,
                        rawTitle,
                        startTime,
                        distanceText,
                        surfaceText,
                        venueName,
                        venueCode,
                        weatherText,
                        trackConditionText
                ));
            } catch (RaceListCrawlerException e) {
                throw e;
            } catch (RuntimeException e) {
                logger.warn("Failed to parse race item at item index {}.", itemIndex, e);
                throw new RaceListCrawlerException("Failed to parse race item at item index " + itemIndex, e);
            }
        }

        if (nodes.isEmpty()) {
            dumpDebugHtml(html, targetKaisaiId);
        }

        logger.info("Found {} race summary nodes in race list HTML for kaisai_id '{}'.", nodes.size(), targetKaisaiId);
        return nodes;
    }

    public Optional<Element> resolveRaceLink(Element raceItem) {
        if (raceItem == null) {
            return Optional.empty();
        }

        // Case 1: Result page link (result.html)
        Element el = raceItem.selectFirst("a[href*='race/result.html']");
        if (el != null) return Optional.of(el);

        // Case 2: Race overview page link (race.html)
        el = raceItem.selectFirst("a[href*='race/race.html']");
        if (el != null) return Optional.of(el);

        // Case 3: Entry list page link (shutuba.html)
        el = raceItem.selectFirst("a[href*='race/shutuba.html']");
        if (el != null) return Optional.of(el);

        // Case 4: Any anchor with race_id= in href
        el = raceItem.selectFirst("a[href*='race_id=']");
        if (el != null) return Optional.of(el);

        // Case 5: Element with data-race-id attribute
        el = raceItem.selectFirst("[data-race-id]");
        if (el != null) return Optional.of(el);

        // Case 6: Fallback to first anchor element inside race item
        el = raceItem.selectFirst("a[href]");
        if (el != null) return Optional.of(el);

        return Optional.empty();
    }

    private String extractRaceIdFromElement(Element linkEl, String resolvedUrl) {
        String raceId = getQueryParam(resolvedUrl, "race_id");
        if (isValidRaceId(raceId)) {
            return raceId;
        }

        if (linkEl.hasAttr("data-race-id")) {
            String dataId = linkEl.attr("data-race-id").trim();
            if (isValidRaceId(dataId)) {
                return dataId;
            }
        }

        Matcher matcher = RACE_ID_REGEX.matcher(resolvedUrl);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return raceId;
    }

    private List<String> getCandidateHrefs(Element raceItem) {
        List<String> candidates = new ArrayList<>();
        Elements links = raceItem.select("a[href]");
        for (Element link : links) {
            candidates.add(link.attr("href"));
        }
        return candidates;
    }

    private Element findTargetVenueBlock(Elements venueBlocks, String targetKaisaiId) {
        if (venueBlocks.isEmpty()) {
            return null;
        }

        if (!isBlank(targetKaisaiId)) {
            String cleanTargetId = targetKaisaiId.trim();
            for (Element venueBlock : venueBlocks) {
                Elements raceItems = venueBlock.select(RaceListSelectors.RACE_ITEM);
                for (Element raceItem : raceItems) {
                    Optional<Element> linkOpt = resolveRaceLink(raceItem);
                    if (linkOpt.isPresent()) {
                        String rawHref = linkOpt.get().attr("href");
                        String raceId = extractRaceIdFromElement(linkOpt.get(), resolveUrl(rawHref));
                        if (raceId != null && raceId.startsWith(cleanTargetId)) {
                            return venueBlock;
                        }
                    }
                }
            }
        }

        // Fallback 1: Active visible venue block (display: block)
        for (Element venueBlock : venueBlocks) {
            String style = venueBlock.attr("style");
            if (style != null && style.replaceAll("\\s+", "").toLowerCase().contains("display:block")) {
                return venueBlock;
            }
        }

        // Fallback 2: Return first venue block
        return venueBlocks.first();
    }

    private void dumpDebugHtml(String html, String kaisaiId) {
        try {
            File debugDir = new File("debug");
            if (!debugDir.exists()) {
                debugDir.mkdirs();
            }
            String fileName = "race-list-" + (kaisaiId != null ? kaisaiId : "unknown") + ".html";
            File outputFile = new File(debugDir, fileName);
            try (FileWriter writer = new FileWriter(outputFile)) {
                writer.write(html);
            }
            logger.info("Saved debug HTML to: {}", outputFile.getAbsolutePath());
        } catch (Exception e) {
            logger.warn("Failed to save debug HTML for kaisai_id: {}", kaisaiId, e);
        }
    }

    private String extractVenueName(Element venueBlock) {
        Element titleElement = venueBlock.selectFirst(RaceListSelectors.VENUE_TITLE);
        if (titleElement == null) {
            return "";
        }
        return normalizeWhitespace(titleElement.ownText());
    }

    private String extractVenueCode(Element venueBlock) {
        Element codeLink = venueBlock.selectFirst(RaceListSelectors.VENUE_CODE_LINK);
        if (codeLink == null) {
            return "";
        }
        String href = codeLink.attr("href");
        String resolvedUrl = resolveUrl(href);
        String venueCode = getQueryParam(resolvedUrl, "jyo_cd");
        return venueCode == null ? "" : venueCode;
    }

    private String extractWeatherText(Element venueBlock) {
        Element weatherIcon = venueBlock.selectFirst(RaceListSelectors.WEATHER_ICON);
        if (weatherIcon == null) {
            return "";
        }

        String className = weatherIcon.className();
        String[] tokens = className.split("\\s+");
        for (String token : tokens) {
            if (token.startsWith("Weather")) {
                return token;
            }
        }
        return "";
    }

    private String extractTrackCondition(Element venueBlock, String selector) {
        Element conditionElement = venueBlock.selectFirst(selector);
        if (conditionElement == null) {
            return "";
        }
        return normalizeWhitespace(conditionElement.text());
    }

    private String resolveTrackCondition(String surfaceText, String dirtTrackCondition, String turfTrackCondition) {
        if (surfaceText != null) {
            String normalizedSurface = surfaceText.trim().toLowerCase();
            if (normalizedSurface.contains("dart")) {
                return dirtTrackCondition;
            }
            if (normalizedSurface.contains("shiba")) {
                return turfTrackCondition;
            }
        }

        if (!isBlank(dirtTrackCondition)) {
            return dirtTrackCondition;
        }
        if (!isBlank(turfTrackCondition)) {
            return turfTrackCondition;
        }
        return "";
    }

    private String extractDistanceText(Element surfaceElement) {
        if (surfaceElement == null) {
            return "";
        }

        String text = normalizeWhitespace(surfaceElement.text());
        Matcher matcher = DISTANCE_PATTERN.matcher(text);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group(1) + "m";
    }

    private String extractText(Element element) {
        if (element == null) {
            return "";
        }
        return normalizeWhitespace(element.text());
    }

    private String normalizeWhitespace(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("\\s+", " ").trim();
    }

    private String resolveUrl(String url) {
        if (isBlank(url)) {
            return "";
        }
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        if (url.startsWith("../")) {
            return "https://nar.netkeiba.com/" + url.substring(3);
        }
        if (url.startsWith("/")) {
            return "https://nar.netkeiba.com" + url;
        }
        return "https://nar.netkeiba.com/" + url;
    }

    private String getQueryParam(String url, String paramName) {
        try {
            java.net.URI uri = new java.net.URI(url);
            String query = uri.getQuery();
            if (query == null || query.isBlank()) {
                return null;
            }

            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                if (idx > 0 && pair.substring(0, idx).equals(paramName)) {
                    return pair.substring(idx + 1);
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to parse query parameter '{}' from URL: {}", paramName, url, e);
            return null;
        }
        return null;
    }

    private boolean isValidRaceId(String raceId) {
        return raceId != null && raceId.matches(RACE_ID_PATTERN);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
