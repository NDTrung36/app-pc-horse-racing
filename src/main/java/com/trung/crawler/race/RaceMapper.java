package com.trung.crawler.race;

import com.trung.crawler.core.Mapper;
import com.trung.model.CornerInfo;
import com.trung.model.RaceInfo;
import com.trung.model.RaceMetadata;
import com.trung.model.RaceResultRow;
import com.trung.model.RefundInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RaceMapper implements Mapper<RaceNode, RaceInfo> {
    private static final Logger logger = LoggerFactory.getLogger(RaceMapper.class);

    private static final Pattern DISTANCE_PATTERN = Pattern.compile("(\\d{3,4})m");
    private static final Pattern PRIZE_NUM_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?)");
    private static final Pattern SESSION_PATTERN = Pattern.compile("(\\d+)回");
    private static final Pattern DAY_PATTERN = Pattern.compile("(\\d+)日目");
    private static final Pattern VENUE_PATTERN = Pattern.compile("\\d+回\\s*([^\\d\\s]+)\\s*\\d+日目");
    private static final Pattern HORSE_COUNT_PATTERN = Pattern.compile("(\\d+)頭");
    private static final Pattern WEIGHT_CHANGE_PATTERN = Pattern.compile("(\\d{3})(?:\\(([-+]?\\d+|前計不|計不)?\\))?");
    private static final Pattern PAYOUT_CLEAN_PATTERN = Pattern.compile("[^\\d.]");

    @Override
    public RaceInfo map(RaceNode node) {
        if (node == null) {
            return null;
        }

        RaceInfo info = new RaceInfo();
        RaceMetadata metadata = info.getMetadata();

        metadata.setRaceId(node.getRawRaceId());
        metadata.setKaisaiId(node.getRawKaisaiId());
        metadata.setRaceNumber(node.getRawRaceNumber());
        metadata.setRaceName(node.getRawRaceName());
        metadata.setStartTime(node.getRawStartTime());

        mapSurface(node, info);
        mapWeather(node, info);
        mapTrackCondition(node, info);
        mapDirection(node, info);
        mapMetadataText(node, info);
        mapPrize(node, info);
        mapStatus(node, info);
        mapResultRows(node, info);
        mapRefund(node, info);
        mapCorner(node, info);

        logger.info("Mapped RaceInfo: ID={}, Name={}, Status={}, Horses={}, Refunds={}, Corners={}",
                info.getRaceId(), info.getRaceName(), info.getStatus(),
                info.getResultRows().size(), info.getRefundInfos().size(), info.getCornerInfos().size());
        return info;
    }

    public void mapSurface(RaceNode node, RaceInfo info) {
        String raw = node.getRawDistanceSurface();
        if (raw == null || raw.isBlank()) {
            info.setSurface("UNKNOWN");
            return;
        }

        if (raw.contains("ダ")) {
            info.setSurface("DIRT");
        } else if (raw.contains("芝")) {
            info.setSurface("TURF");
        } else if (raw.contains("障")) {
            info.setSurface("JUMP");
        } else {
            info.setSurface("UNKNOWN");
        }

        Matcher matcher = DISTANCE_PATTERN.matcher(raw);
        if (matcher.find()) {
            try {
                info.setDistance(Integer.parseInt(matcher.group(1)));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public void mapWeather(RaceNode node, RaceInfo info) {
        String text = node.getRawWeatherText();
        if (text != null && !text.isBlank()) {
            if (text.contains("晴")) {
                info.setWeather("SUNNY");
                return;
            } else if (text.contains("曇")) {
                info.setWeather("CLOUDY");
                return;
            } else if (text.contains("小雨")) {
                info.setWeather("LIGHT_RAIN");
                return;
            } else if (text.contains("雨")) {
                info.setWeather("RAINY");
                return;
            } else if (text.contains("雪")) {
                info.setWeather("SNOWY");
                return;
            }
        }

        String iconClass = node.getRawWeatherIconClass();
        if (iconClass != null && !iconClass.isBlank()) {
            if (iconClass.contains("Weather01")) {
                info.setWeather("SUNNY");
                return;
            } else if (iconClass.contains("Weather02")) {
                info.setWeather("CLOUDY");
                return;
            } else if (iconClass.contains("Weather03")) {
                info.setWeather("RAINY");
                return;
            } else if (iconClass.contains("Weather04")) {
                info.setWeather("LIGHT_RAIN");
                return;
            } else if (iconClass.contains("Weather05")) {
                info.setWeather("SNOWY");
                return;
            }
        }

        info.setWeather("UNKNOWN");
    }

    public void mapTrackCondition(RaceNode node, RaceInfo info) {
        String raw = node.getRawTrackCondition();
        if (raw == null || raw.isBlank()) {
            info.setTrackCondition("UNKNOWN");
            return;
        }

        if (raw.contains("不良")) {
            info.setTrackCondition("BAD");
        } else if (raw.contains("稍重") || raw.contains("稍")) {
            info.setTrackCondition("SLIGHTLY_HEAVY");
        } else if (raw.contains("重")) {
            info.setTrackCondition("HEAVY");
        } else if (raw.contains("良")) {
            info.setTrackCondition("GOOD");
        } else {
            info.setTrackCondition("UNKNOWN");
        }
    }

    public void mapDirection(RaceNode node, RaceInfo info) {
        String dir = node.getRawDirection();
        if (dir == null || dir.isBlank()) {
            info.setTrackDirection("UNKNOWN");
            return;
        }

        if (dir.contains("右")) {
            info.setTrackDirection("RIGHT");
        } else if (dir.contains("左")) {
            info.setTrackDirection("LEFT");
        } else if (dir.contains("直")) {
            info.setTrackDirection("STRAIGHT");
        } else {
            info.setTrackDirection("UNKNOWN");
        }
    }

    public void mapMetadataText(RaceNode node, RaceInfo info) {
        String text = node.getRawVenueSessionDay();
        if (text != null && !text.isBlank()) {
            Matcher sessionMatcher = SESSION_PATTERN.matcher(text);
            if (sessionMatcher.find()) {
                info.setSessionNumber(sessionMatcher.group(1));
            }

            Matcher dayMatcher = DAY_PATTERN.matcher(text);
            if (dayMatcher.find()) {
                info.setMeetingDay(dayMatcher.group(1));
            }

            Matcher venueMatcher = VENUE_PATTERN.matcher(text);
            if (venueMatcher.find()) {
                info.setVenueName(venueMatcher.group(1));
            }
        }

        String countText = node.getRawHorseCount();
        if (countText != null && !countText.isBlank()) {
            Matcher countMatcher = HORSE_COUNT_PATTERN.matcher(countText);
            if (countMatcher.find()) {
                try {
                    info.setHorseCount(Integer.parseInt(countMatcher.group(1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    public void mapPrize(RaceNode node, RaceInfo info) {
        String raw = node.getRawPrize();
        if (raw == null || raw.isBlank()) {
            info.setPrizeList(new ArrayList<>());
            return;
        }

        List<BigDecimal> prizes = new ArrayList<>();
        Matcher matcher = PRIZE_NUM_PATTERN.matcher(raw);
        while (matcher.find()) {
            try {
                prizes.add(new BigDecimal(matcher.group(1)));
            } catch (Exception ignored) {
            }
        }
        info.setPrizeList(prizes);
    }

    public void mapStatus(RaceNode node, RaceInfo info) {
        String rawStatus = node.getRawStatus();
        if (rawStatus != null) {
            if (rawStatus.contains("中止")) {
                info.setStatus("ABANDONED");
                return;
            } else if (rawStatus.contains("取消")) {
                info.setStatus("CANCELLED");
                return;
            }
        }

        boolean hasCancelledRow = false;
        boolean hasNormalRow = false;
        for (RaceResultRowNode rowNode : node.getRawResultRows()) {
            String pos = rowNode.getRawFinishPosition();
            if (pos != null && (pos.contains("取") || pos.contains("取消"))) {
                hasCancelledRow = true;
            } else if (pos != null && pos.contains("中止")) {
                info.setStatus("ABANDONED");
                return;
            } else {
                hasNormalRow = true;
            }
        }

        if (hasCancelledRow && !hasNormalRow) {
            info.setStatus("CANCELLED");
        } else {
            info.setStatus("COMPLETED");
        }
    }

    public void mapResultRows(RaceNode node, RaceInfo info) {
        List<RaceResultRow> rows = new ArrayList<>();
        for (RaceResultRowNode rawRow : node.getRawResultRows()) {
            RaceResultRow row = new RaceResultRow();
            row.setFinishPosition(rawRow.getRawFinishPosition());
            row.setGate(rawRow.getRawGate());
            row.setHorseNumber(rawRow.getRawHorseNumber());
            row.setHorseName(rawRow.getRawHorseName());
            row.setHorseUrl(normalizeHorseUrl(rawRow.getRawHorseUrl()));
            row.setSexAge(rawRow.getRawSexAge());
            row.setJockeyName(rawRow.getRawJockeyName());
            row.setJockeyWeight(rawRow.getRawJockeyWeight());
            row.setTime(rawRow.getRawTime());
            row.setMargin(rawRow.getRawMargin());
            row.setPopularity(rawRow.getRawPopularity());
            row.setOdds(rawRow.getRawOdds());
            row.setLast3F(rawRow.getRawLast3F());
            row.setTrainerName(rawRow.getRawTrainerName());
            row.setTrainerRegion(rawRow.getRawTrainerRegion());
            row.setTrainerUrl(rawRow.getRawTrainerUrl());

            mapHorseWeight(rawRow.getRawHorseWeight(), row);
            rows.add(row);
        }
        info.setResultRows(rows);
    }

    public void mapRefund(RaceNode node, RaceInfo info) {
        List<RefundInfo> refundInfos = new ArrayList<>();
        for (RefundNode rawRefund : node.getRawRefundNodes()) {
            BigDecimal payout = null;
            if (rawRefund.getRawPayoutAmount() != null) {
                String cleanPayout = PAYOUT_CLEAN_PATTERN.matcher(rawRefund.getRawPayoutAmount()).replaceAll("");
                if (!cleanPayout.isBlank()) {
                    try {
                        payout = new BigDecimal(cleanPayout);
                    } catch (Exception ignored) {
                    }
                }
            }
            refundInfos.add(new RefundInfo(
                    rawRefund.getRawTicketType(),
                    rawRefund.getRawHorseNumbers(),
                    payout,
                    rawRefund.getRawPopularityRank()
            ));
        }
        info.setRefundInfos(refundInfos);
    }

    public void mapCorner(RaceNode node, RaceInfo info) {
        List<CornerInfo> cornerInfos = new ArrayList<>();
        for (CornerNode rawCorner : node.getRawCornerNodes()) {
            cornerInfos.add(new CornerInfo(
                    rawCorner.getRawCornerName(),
                    rawCorner.getRawPassingOrder()
            ));
        }
        info.setCornerInfos(cornerInfos);
    }

    private void mapHorseWeight(String rawWeight, RaceResultRow row) {
        if (rawWeight == null || rawWeight.isBlank()) {
            return;
        }

        Matcher matcher = WEIGHT_CHANGE_PATTERN.matcher(rawWeight);
        if (matcher.find()) {
            row.setHorseWeight(matcher.group(1));
            row.setHorseWeightChange(matcher.group(2) != null ? matcher.group(2) : "0");
        } else {
            row.setHorseWeight(rawWeight);
        }
    }

    private String normalizeHorseUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        if (trimmed.startsWith("/")) {
            return "https://db.netkeiba.com" + trimmed;
        }
        return "https://db.netkeiba.com/" + trimmed;
    }
}
