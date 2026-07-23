package com.trung.crawler.race;

import com.trung.crawler.core.Parser;
import com.trung.exception.RaceCrawlerException;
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
//Chỉ parse HTML bằng Jsoup.
//
//Đầu ra:
//
//- RaceNode
//- RaceResultRowNode
//- RefundNode
//- CornerNode
public class RaceParser implements Parser<RaceNode> {
    private static final Logger logger = LoggerFactory.getLogger(RaceParser.class);

    private static final Pattern START_TIME_PATTERN = Pattern.compile("(\\d{1,2}:\\d{2})\\s*発走");
    private static final Pattern DISTANCE_SURFACE_PATTERN = Pattern.compile("([ダ芝障]?\\d{3,4}m)");
    private static final Pattern DIRECTION_PATTERN = Pattern.compile("\\(([右左直])\\)");
    private static final Pattern WEATHER_PATTERN = Pattern.compile("天候:\\s*([^\\s/]+)");
    private static final Pattern RACE_ID_PATTERN = Pattern.compile("race_id=(\\d{12})");

    @Override
    public List<RaceNode> parse(String html) {
        if (html == null || html.isBlank()) {
            throw new RaceCrawlerException("HTML content cannot be null or empty.");
        }

        if (html.contains("メンテナンス中") || html.contains("Only maintenance")) {
            throw new RaceCrawlerException("Maintenance page detected.");
        }

        Document doc;
        try {
            doc = Jsoup.parse(html);
        } catch (Exception e) {
            throw new RaceCrawlerException("Failed to parse malformed HTML.", e);
        }

        Element headerBox = doc.selectFirst(RaceSelectors.RACE_HEADER_BOX);
        Element resultTable = doc.selectFirst(RaceSelectors.RESULT_TABLE);

        if (headerBox == null && resultTable == null) {
            throw new RaceCrawlerException("Invalid or missing race page.");
        }

        if (resultTable == null && !isCancelledOrAbandonedPage(doc, html)) {
            throw new RaceCrawlerException("Result table not found.");
        }

        RaceNode node = new RaceNode();

        extractRaceIds(doc, html, node);

        logger.info("Parsing race header...");
        parseHeader(doc, node);

        logger.info("Parsing race metadata...");
        parseMetadata(doc, node);

        logger.info("Parsing result table...");
        parseResultRows(doc, node);

        logger.info("Parsing refund...");
        parseRefund(doc, node);

        logger.info("Parsing corner...");
        parseCorner(doc, node);

        logger.info("Parsed RaceNode");
        return List.of(node);
    }

    public void parseHeader(Document doc, RaceNode node) {
        Element raceNumEl = doc.selectFirst(RaceSelectors.RACE_NUMBER);
        if (raceNumEl != null) {
            String text = raceNumEl.text().trim();
            node.setRawRaceNumber(text.isEmpty() ? null : text);
        }

        Element raceNameEl = doc.selectFirst(RaceSelectors.RACE_NAME);
        if (raceNameEl != null) {
            String text = raceNameEl.text().trim();
            node.setRawRaceName(text.isEmpty() ? null : text);
        }
    }

    public void parseMetadata(Document doc, RaceNode node) {
        Element raceData01 = doc.selectFirst(RaceSelectors.RACE_DATA_01);
        if (raceData01 != null) {
            String fullText01 = raceData01.text();

            Matcher timeMatcher = START_TIME_PATTERN.matcher(fullText01);
            if (timeMatcher.find()) {
                node.setRawStartTime(timeMatcher.group(1));
            }

            Matcher distMatcher = DISTANCE_SURFACE_PATTERN.matcher(fullText01);
            if (distMatcher.find()) {
                node.setRawDistanceSurface(distMatcher.group(1));
            } else {
                Element distanceSpan = raceData01.selectFirst("span");
                if (distanceSpan != null && !distanceSpan.text().isBlank()) {
                    node.setRawDistanceSurface(distanceSpan.text().trim());
                }
            }

            Matcher dirMatcher = DIRECTION_PATTERN.matcher(fullText01);
            if (dirMatcher.find()) {
                node.setRawDirection(dirMatcher.group(1));
            }

            Matcher weatherMatcher = WEATHER_PATTERN.matcher(fullText01);
            if (weatherMatcher.find()) {
                node.setRawWeatherText(weatherMatcher.group(1));
            }

            Element weatherIcon = raceData01.selectFirst("span[class*='Icon_Weather']");
            if (weatherIcon != null) {
                node.setRawWeatherIconClass(weatherIcon.className());
            }

            Element trackSpan = raceData01.selectFirst("span.Item04");
            if (trackSpan != null) {
                String text = trackSpan.text().trim();
                node.setRawTrackCondition(text.isEmpty() ? null : text);
            }
        }

        Element raceData02 = doc.selectFirst(RaceSelectors.RACE_DATA_02);
        if (raceData02 != null) {
            Elements spans = raceData02.select("span");
            StringBuilder metadataBuilder = new StringBuilder();
            for (Element span : spans) {
                String text = span.text().trim();
                if (!text.isEmpty()) {
                    metadataBuilder.append(text).append(" ");
                    if (text.contains("賞金") || text.contains("本賞金")) {
                        node.setRawPrize(text);
                    } else if (text.contains("頭")) {
                        node.setRawHorseCount(text);
                    }
                }
            }
            String combined = metadataBuilder.toString().trim();
            if (!combined.isEmpty()) {
                node.setRawVenueSessionDay(combined);
                node.setRawRaceClassAge(combined);
            }
        }
    }

    public void parseResultRows(Document doc, RaceNode node) {
        Elements rows = doc.select(RaceSelectors.RESULT_ROWS);
        if (rows.isEmpty()) {
            return;
        }

        List<RaceResultRowNode> rowNodes = new ArrayList<>();
        for (Element tr : rows) {
            RaceResultRowNode row = new RaceResultRowNode();

            Element rankEl = tr.selectFirst("td.Result_Num div.Rank");
            if (rankEl != null) {
                row.setRawFinishPosition(rankEl.text().trim());
            }

            Elements numCels = tr.select("td.Num");
            if (numCels.size() >= 1) {
                row.setRawGate(numCels.get(0).text().trim());
            }
            if (numCels.size() >= 2) {
                row.setRawHorseNumber(numCels.get(1).text().trim());
            }

            Element horseLink = tr.selectFirst("td.Horse_Info span.Horse_Name a");
            if (horseLink != null) {
                row.setRawHorseName(horseLink.text().trim());
                row.setRawHorseUrl(horseLink.attr("href").trim());
            }

            Element sexAgeEl = tr.selectFirst("td.Horse_Info div.Horse_Info_Detail span.Detail_Left");
            if (sexAgeEl != null) {
                row.setRawSexAge(sexAgeEl.text().trim());
            }

            Element weightEl = tr.selectFirst("td.Jockey_Info span.JockeyWeight");
            if (weightEl != null) {
                row.setRawJockeyWeight(weightEl.text().trim());
            }

            Element jockeyLink = tr.selectFirst("td.Jockey a");
            if (jockeyLink != null) {
                row.setRawJockeyName(jockeyLink.text().trim());
                row.setRawHorseUrl(jockeyLink.attr("href").trim());
            }

            Elements raceTimeSpans = tr.select("td.Time span.RaceTime");
            if (raceTimeSpans.size() >= 1) {
                row.setRawTime(raceTimeSpans.get(0).text().trim());
            }
            if (raceTimeSpans.size() >= 2) {
                row.setRawMargin(raceTimeSpans.get(1).text().trim());
            }

            Element popEl = tr.selectFirst("td.Odds span.OddsPeople");
            if (popEl != null) {
                row.setRawPopularity(popEl.text().trim());
            }

            Element oddsEl = tr.selectFirst("td.Odds span.Odds_Ninki");
            if (oddsEl != null) {
                row.setRawOdds(oddsEl.text().trim());
            }

            Elements timeCels = tr.select("td.Time");
            for (Element timeTd : timeCels) {
                if (timeTd.select("span.RaceTime").isEmpty()) {
                    String last3fText = timeTd.text().trim();
                    if (!last3fText.isBlank() && last3fText.matches("\\d+\\.\\d+")) {
                        row.setRawLast3F(last3fText);
                        break;
                    }
                }
            }

            Element trainerLink = tr.selectFirst("td.Trainer a");
            if (trainerLink != null) {
                row.setRawTrainerName(trainerLink.text().trim());
                row.setRawTrainerUrl(trainerLink.attr("href").trim());
            }

            Element trainerRegionEl = tr.selectFirst("td.Trainer span.LabelGray");
            if (trainerRegionEl != null) {
                row.setRawTrainerRegion(trainerRegionEl.text().trim());
            }

            Element horseWeightTd = tr.selectFirst("td.Weight");
            if (horseWeightTd != null) {
                row.setRawHorseWeight(horseWeightTd.text().trim());
            }

            rowNodes.add(row);
        }

        node.setRawResultRows(rowNodes);
    }

    public void parseRefund(Document doc, RaceNode node) {
        Elements rows = doc.select(RaceSelectors.REFUND_TABLE + " tr");
        if (rows.isEmpty()) {
            return;
        }

        List<RefundNode> refundNodes = new ArrayList<>();
        for (Element tr : rows) {
            Elements cels = tr.select("th, td");
            if (cels.size() >= 3) {
                String type = cels.get(0).text().trim();
                String nums = cels.get(1).text().trim();
                String payout = cels.get(2).text().trim();
                String ninki = cels.size() >= 4 ? cels.get(3).text().trim() : "";
                refundNodes.add(new RefundNode(type, nums, payout, ninki));
            }
        }
        node.setRawRefundNodes(refundNodes);
    }

    public void parseCorner(Document doc, RaceNode node) {
        Elements rows = doc.select(RaceSelectors.CORNER_TABLE + " tr");
        if (rows.isEmpty()) {
            return;
        }

        List<CornerNode> cornerNodes = new ArrayList<>();
        for (Element tr : rows) {
            Elements cels = tr.select("th, td");
            if (cels.size() >= 2) {
                cornerNodes.add(new CornerNode(cels.get(0).text().trim(), cels.get(1).text().trim()));
            } else if (!tr.text().isBlank()) {
                cornerNodes.add(new CornerNode("Corner", tr.text().trim()));
            }
        }
        node.setRawCornerNodes(cornerNodes);
    }

    private void extractRaceIds(Document doc, String html, RaceNode node) {
        Matcher matcher = RACE_ID_PATTERN.matcher(html);
        if (matcher.find()) {
            String fullRaceId = matcher.group(1);
            node.setRawRaceId(fullRaceId);
            if (fullRaceId.length() >= 10) {
                node.setRawKaisaiId(fullRaceId.substring(0, 10));
            }
        }
    }

    private boolean isCancelledOrAbandonedPage(Document doc, String html) {
        return html.contains("中止") || html.contains("取消") || html.contains("レース中止") || html.contains("レース取消");
    }
}
