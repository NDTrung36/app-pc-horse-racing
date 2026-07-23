package com.trung.crawler.race_list;

import com.trung.crawler.core.Parser;
import com.trung.exception.RaceListCrawlerException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lớp RaceListParser dùng để phân tích cú pháp HTML danh sách đua ngựa
 * và trích xuất thông tin tóm tắt các cuộc đua (RaceSummaryNode)
 */
public class RaceListParser implements Parser<RaceSummaryNode> {
    private static final Logger logger = LoggerFactory.getLogger(RaceListParser.class);
    // Mô hình regex để xác thực race_id (phải là 12 chữ số)
    private static final String RACE_ID_PATTERN = "^\\d{12}$";
    // Mô hình regex để trích xuất khoảng cách từ văn bản
    private static final Pattern DISTANCE_PATTERN = Pattern.compile("(\\d+)");

    // ID cuộc đua đích cần tìm kiếm
    private String targetKaisaiId;

    /**
     * Đặt ID cuộc đua đích
     */
    public void setTargetKaisaiId(String targetKaisaiId) {
        this.targetKaisaiId = targetKaisaiId;
    }

    /**
     * Lấy ID cuộc đua đích
     */
    public String getTargetKaisaiId() {
        return targetKaisaiId;
    }

    /**
     * Phân tích HTML với ID cuộc đua đích được chỉ định
     */
    public List<RaceSummaryNode> parse(String html, String targetKaisaiId) {
        setTargetKaisaiId(targetKaisaiId);
        return parse(html);
    }

    /**
     * Phân tích HTML và trích xuất danh sách các nút tóm tắt cuộc đua
     */
    @Override
    public List<RaceSummaryNode> parse(String html) {
        // Kiểm tra HTML có trống hoặc null không
        if (html == null || html.isBlank()) {
            logger.warn("Received empty or null HTML content for parsing.");
            return new ArrayList<>();
        }

        // Phân tích HTML thành Document
        Document doc = Jsoup.parse(html);
        // Tìm phần thân danh sách đua
        Element bodyRoot = doc.selectFirst(RaceListSelectors.RACE_LIST_BODY);
        if (bodyRoot == null) {
            logger.warn("Race list body ({}) not found in HTML. Page may be under maintenance or structure changed.",
                    RaceListSelectors.RACE_LIST_BODY);
            throw new RaceListCrawlerException("Race list body (" + RaceListSelectors.RACE_LIST_BODY + ") not found in HTML.");
        }

        // Tìm tất cả khối địa điểm đua
        Elements venueBlocks = bodyRoot.select(RaceListSelectors.VENUE_BLOCK);
        if (venueBlocks.isEmpty()) {
            logger.info("No race venue blocks found in race list HTML.");
            return new ArrayList<>();
        }

        // Tìm khối địa điểm đua đích dựa trên ID
        Element targetVenueBlock = findTargetVenueBlock(venueBlocks, targetKaisaiId);
        if (targetVenueBlock == null) {
            logger.info("Target venue block for kaisai_id '{}' not found in race list HTML.", targetKaisaiId);
            return new ArrayList<>();
        }

        // Trích xuất thông tin về địa điểm đua
        String venueName = extractVenueName(targetVenueBlock);
        String venueCode = extractVenueCode(targetVenueBlock);
        String weatherText = extractWeatherText(targetVenueBlock);
        String dirtTrackCondition = extractTrackCondition(targetVenueBlock, RaceListSelectors.DIRT_TRACK_CONDITION);
        String turfTrackCondition = extractTrackCondition(targetVenueBlock, RaceListSelectors.TURF_TRACK_CONDITION);

        // Tìm tất cả các mục đua trong khối địa điểm
        Elements raceItems = targetVenueBlock.select(RaceListSelectors.RACE_ITEM);
        if (raceItems.isEmpty()) {
            return new ArrayList<>();
        }

        // Xử lý từng mục đua
        List<RaceSummaryNode> nodes = new ArrayList<>();
        for (int itemIndex = 0; itemIndex < raceItems.size(); itemIndex++) {
            Element raceItem = raceItems.get(itemIndex);
            try {
                // Tìm liên kết chính thức của cuộc đua
                Element canonicalLink = raceItem.selectFirst(RaceListSelectors.CANONICAL_RACE_LINK);
                if (canonicalLink == null) {
                    logger.warn("Skipped race item at item index {} due to missing canonical race result link.", itemIndex);
                    continue;
                }

                // Lấy URL từ thuộc tính href
                String rawHref = canonicalLink.attr("href");
                if (isBlank(rawHref)) {
                    logger.warn("Skipped race item at item index {} due to empty href attribute.", itemIndex);
                    continue;
                }

                // Chuyển đổi URL thành dạng đầy đủ
                String raceUrl = resolveUrl(rawHref);
                // Trích xuất race_id từ tham số query
                String raceId = getQueryParam(raceUrl, "race_id");
                if (!isValidRaceId(raceId)) {
                    logger.warn("Skipped race item at item index {} due to invalid race_id: {}", itemIndex, raceId);
                    continue;
                }

                // Trích xuất các thông tin về cuộc đua
                String raceNumber = extractText(raceItem.selectFirst(RaceListSelectors.RACE_NUMBER));
                String rawTitle = extractText(raceItem.selectFirst(RaceListSelectors.RACE_TITLE));
                String raceName = rawTitle;
                String startTime = extractText(raceItem.selectFirst(RaceListSelectors.START_TIME));

                // Trích xuất thông tin về bề mặt đường đua
                Element surfaceElement = raceItem.selectFirst(RaceListSelectors.RACE_SURFACE);
                String surfaceText = surfaceElement != null ? surfaceElement.className() : "";
                String distanceText = extractDistanceText(surfaceElement);
                String trackConditionText = resolveTrackCondition(surfaceText, dirtTrackCondition, turfTrackCondition);

                // Tạo nút tóm tắt cuộc đua và thêm vào danh sách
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
                throw new RaceListCrawlerException(
                        "Failed to parse race item at item index " + itemIndex, e);
            }
        }

        logger.info("Found {} race summary nodes in race list HTML for kaisai_id '{}'.", nodes.size(), targetKaisaiId);
        return nodes;
    }

    /**
     * Tìm khối địa điểm đua đích dựa trên ID cuộc đua
     * Ưu tiên: ID khớp > Khối đang hiển thị > Khối đầu tiên
     */
    private Element findTargetVenueBlock(Elements venueBlocks, String targetKaisaiId) {
        if (venueBlocks.isEmpty()) {
            return null;
        }

        // Nếu có ID mục tiêu, tìm khối chứa cuộc đua bắt đầu với ID đó
        if (!isBlank(targetKaisaiId)) {
            String cleanTargetId = targetKaisaiId.trim();
            for (Element venueBlock : venueBlocks) {
                Elements raceItems = venueBlock.select(RaceListSelectors.RACE_ITEM);
                for (Element raceItem : raceItems) {
                    Element canonicalLink = raceItem.selectFirst(RaceListSelectors.CANONICAL_RACE_LINK);
                    if (canonicalLink != null) {
                        String rawHref = canonicalLink.attr("href");
                        String raceId = getQueryParam(resolveUrl(rawHref), "race_id");
                        if (raceId != null && raceId.startsWith(cleanTargetId)) {
                            return venueBlock;
                        }
                    }
                }
            }
        }

        // Fallback 1: Tìm khối địa điểm đang hiển thị (display: block)
        for (Element venueBlock : venueBlocks) {
            String style = venueBlock.attr("style");
            if (style != null && style.replaceAll("\\s+", "").toLowerCase().contains("display:block")) {
                return venueBlock;
            }
        }

        // Fallback 2: Trả về khối địa điểm đầu tiên
        return venueBlocks.first();
    }

    /**
     * Trích xuất tên địa điểm đua từ khối địa điểm
     */
    private String extractVenueName(Element venueBlock) {
        Element titleElement = venueBlock.selectFirst(RaceListSelectors.VENUE_TITLE);
        if (titleElement == null) {
            return "";
        }
        return normalizeWhitespace(titleElement.ownText());
    }

    /**
     * Trích xuất mã địa điểm đua từ liên kết
     */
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

    /**
     * Trích xuất thông tin thời tiết từ biểu tượng thời tiết
     */
    private String extractWeatherText(Element venueBlock) {
        Element weatherIcon = venueBlock.selectFirst(RaceListSelectors.WEATHER_ICON);
        if (weatherIcon == null) {
            return "";
        }

        String className = weatherIcon.className();
        String[] tokens = className.split("\\s+");
        // Tìm token bắt đầu với "Weather"
        for (String token : tokens) {
            if (token.startsWith("Weather")) {
                return token;
            }
        }
        return "";
    }

    /**
     * Trích xuất điều kiện đường đua từ phần tử được chỉ định
     */
    private String extractTrackCondition(Element venueBlock, String selector) {
        Element conditionElement = venueBlock.selectFirst(selector);
        if (conditionElement == null) {
            return "";
        }
        return normalizeWhitespace(conditionElement.text());
    }

    /**
     * Xác định điều kiện đường đua dựa trên loại bề mặt
     * Nếu bề mặt là đất hoặc cỏ, trả về điều kiện tương ứng
     */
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

        // Nếu không xác định được loại bề mặt, trả về điều kiện đất hoặc cỏ
        if (!isBlank(dirtTrackCondition)) {
            return dirtTrackCondition;
        }
        if (!isBlank(turfTrackCondition)) {
            return turfTrackCondition;
        }
        return "";
    }

    /**
     * Trích xuất khoảng cách từ phần tử bề mặt đường đua
     */
    private String extractDistanceText(Element surfaceElement) {
        if (surfaceElement == null) {
            return "";
        }

        String text = normalizeWhitespace(surfaceElement.text());
        Matcher matcher = DISTANCE_PATTERN.matcher(text);
        if (!matcher.find()) {
            return "";
        }
        // Trả về khoảng cách với đơn vị mét
        return matcher.group(1) + "m";
    }

    /**
     * Trích xuất văn bản từ phần tử
     */
    private String extractText(Element element) {
        if (element == null) {
            return "";
        }
        return normalizeWhitespace(element.text());
    }

    /**
     * Chuẩn hóa khoảng trắng trong chuỗi
     * Thay thế các khoảng trắng liên tiếp bằng một khoảng trắng duy nhất
     */
    private String normalizeWhitespace(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("\\s+", " ").trim();
    }

    /**
     * Chuyển đổi URL tương đối thành URL tuyệt đối
     */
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

    /**
     * Trích xuất giá trị của tham số query từ URL
     */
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

    /**
     * Kiểm tra xem race_id có hợp lệ không (phải là 12 chữ số)
     */
    private boolean isValidRaceId(String raceId) {
        return raceId != null && raceId.matches(RACE_ID_PATTERN);
    }

    /**
     * Kiểm tra xem chuỗi có trống hoặc null không
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}