package com.trung.crawler.trainer;

import com.trung.crawler.core.Parser;
import com.trung.exception.TrainerCrawlerException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrainerParser implements Parser<TrainerNode> {
    private static final Logger logger = LoggerFactory.getLogger(TrainerParser.class);

    @Override
    public List<TrainerNode> parse(String html) {
        if (html == null || html.isBlank()) {
            throw new TrainerCrawlerException("HTML content cannot be null or empty.");
        }

        if (html.contains("ただいまメンテナンス中です") || html.contains("メンテナンス")) {
            throw new TrainerCrawlerException("Maintenance page detected.");
        }

        Document doc = Jsoup.parse(html);
        validateDocument(doc);

        TrainerNode trainerNode = new TrainerNode();
        if (doc.select(TrainerSelectors.PROFILE_TABLE).first() != null || doc.select(TrainerSelectors.NAME_TEXT).first() != null) {
            TrainerProfileNode profileNode = parseProfile(doc);
            trainerNode.setProfileNode(profileNode);
        }

        if (doc.select(TrainerSelectors.RACE_HISTORY_TABLE).first() != null) {
            List<TrainerRaceHistoryNode> historyNodes = parseHistory(doc);
            trainerNode.setRaceHistoryNodes(historyNodes);
        }

        return List.of(trainerNode);
    }

    public TrainerProfileNode parseProfile(Document doc) {
        if (doc == null) {
            throw new TrainerCrawlerException("Document cannot be null.");
        }

        validateDocument(doc);

        Element profileTable = doc.select(TrainerSelectors.PROFILE_TABLE).first();
        Element nameElem = doc.select(TrainerSelectors.NAME_TEXT).first();

        if (profileTable == null && nameElem == null) {
            throw new TrainerCrawlerException("Invalid Trainer Detail page: profile table and name block not found.");
        }

        TrainerProfileNode profileNode = new TrainerProfileNode();

        // 1. Parse Name block: <h1>川島雅人（カワシママサト）</h1>
        if (nameElem != null) {
            String fullText = nameElem.text().trim();
            profileNode.setRawNameText(fullText);

            if (fullText.contains("（")) {
                int idx = fullText.indexOf("（");
                profileNode.setRawKanjiName(fullText.substring(0, idx).trim());

                int endIdx = fullText.indexOf("）", idx);
                if (endIdx > idx) {
                    profileNode.setRawKatakanaName(fullText.substring(idx + 1, endIdx).trim());
                } else {
                    profileNode.setRawKatakanaName(fullText.substring(idx + 1).trim());
                }
            } else {
                profileNode.setRawKanjiName(fullText);
            }
        }

        // 2. Parse txt_01: <p class="txt_01">1973/02/25 地方</p>
        Element txt01 = doc.select(TrainerSelectors.TXT_01).first();
        if (txt01 != null) {
            String txt = txt01.text().trim();
            profileNode.setRawBirthdayAndRegion(txt);

            String[] parts = txt.split("\\s+");
            if (parts.length > 0) {
                profileNode.setRawBirthday(parts[0]);
            }
            if (parts.length > 1) {
                profileNode.setRawRegion(parts[1]);
            }
        }

        // 3. Dynamic Profile Table row extraction (th -> td)
        if (profileTable != null) {
            Elements rows = profileTable.select("tr");
            for (Element tr : rows) {
                Element th = tr.select("th").first();
                Element td = tr.select("td").first();
                if (th == null || td == null) {
                    continue;
                }

                String thText = normalizeJapanese(th.text());
                String tdText = td.text().trim();

                if (thText.contains("出身地")) {
                    profileNode.setRawBirthplace(tdText);
                } else if (thText.contains("デビュー年")) {
                    profileNode.setRawDebutYear(tdText);
                } else if (thText.contains("通算勝利数")) {
                    profileNode.setRawCareerWins(tdText);
                } else if (thText.contains("本年勝利数")) {
                    profileNode.setRawThisYearWins(tdText);
                } else if (thText.contains("通算獲得賞金")) {
                    profileNode.setRawCareerEarnings(tdText);
                } else if (thText.contains("本年獲得賞金")) {
                    profileNode.setRawThisYearEarnings(tdText);
                } else if (thText.contains("重賞勝利数")) {
                    profileNode.setRawGradedWins(tdText);
                } else if (thText.contains("GI勝利数")) {
                    profileNode.setRawG1Wins(tdText);
                } else if (thText.contains("初勝利")) {
                    profileNode.setRawFirstWinText(tdText);
                    Element raceLink = td.select(TrainerSelectors.RACE_LINK).first();
                    if (raceLink != null) {
                        profileNode.setRawFirstWinRaceHref(raceLink.attr("href"));
                    }
                    Element horseLink = td.select(TrainerSelectors.HORSE_LINK).first();
                    if (horseLink != null) {
                        profileNode.setRawFirstWinHorseHref(horseLink.attr("href"));
                    }
                }
            }
        }

        return profileNode;
    }

    public List<TrainerRaceHistoryNode> parseHistory(Document doc) {
        if (doc == null) {
            return new ArrayList<>();
        }

        validateDocument(doc);

        Element raceTable = doc.select(TrainerSelectors.RACE_HISTORY_TABLE).first();
        if (raceTable == null) {
            logger.info("Race history table not found in HTML (trainer may have no race history).");
            return new ArrayList<>();
        }

        // Header-driven column mapping
        Elements ths = raceTable.select("thead tr th");
        if (ths.isEmpty()) {
            ths = raceTable.select("tr th");
        }
        Map<String, Integer> colMap = new HashMap<>();

        for (int i = 0; i < ths.size(); i++) {
            String text = ths.get(i).text().trim();
            if (text.contains("日付")) colMap.put("date", i);
            else if (text.contains("開催")) colMap.put("venue", i);
            else if (text.contains("天気")) colMap.put("weather", i);
            else if (text.equals("R")) colMap.put("raceNumber", i);
            else if (text.contains("レース名")) colMap.put("raceName", i);
            else if (text.contains("頭数")) colMap.put("runnerCount", i);
            else if (text.contains("枠番")) colMap.put("gateNumber", i);
            else if (text.contains("馬番")) colMap.put("horseNumber", i);
            else if (text.contains("単勝")) colMap.put("odds", i);
            else if (text.contains("人気")) colMap.put("popularity", i);
            else if (text.contains("着順")) colMap.put("finish", i);
            else if (text.contains("馬名")) colMap.put("horseName", i);
            else if (text.contains("騎手")) colMap.put("jockey", i);
            else if (text.contains("斤量")) colMap.put("weightCarried", i);
            else if (text.contains("距離")) colMap.put("distance", i);
            else if (text.contains("馬場") && !text.contains("指数")) colMap.put("trackCondition", i);
            else if (text.contains("タイム") && !text.contains("指数")) colMap.put("time", i);
            else if (text.contains("着差")) colMap.put("margin", i);
            else if (text.contains("通過")) colMap.put("cornerPassingOrder", i);
            else if (text.contains("上り")) colMap.put("finalFurlongTime", i);
            else if (text.contains("馬体重")) colMap.put("horseWeight", i);
            else if (text.contains("勝ち馬") || text.contains("勝ち馬/2着馬")) colMap.put("winnerName", i);
            else if (text.contains("賞金")) colMap.put("prizeMoney", i);
        }

        List<TrainerRaceHistoryNode> historyNodes = new ArrayList<>();
        Elements trs = raceTable.select("tbody tr");
        if (trs.isEmpty()) {
            trs = raceTable.select("tr");
        }

        for (Element tr : trs) {
            Elements tds = tr.select("td");
            if (tds.isEmpty()) {
                continue;
            }

            TrainerRaceHistoryNode node = new TrainerRaceHistoryNode();

            node.setRawDate(getTdText(tds, colMap.get("date")));

            Integer venueIdx = colMap.get("venue");
            if (venueIdx != null && venueIdx < tds.size()) {
                Element venueTd = tds.get(venueIdx);
                node.setRawVenue(venueTd.text().trim());
                Element a = venueTd.select(TrainerSelectors.RACE_LINK).first();
                if (a != null) {
                    node.setRawVenueHref(a.attr("href"));
                }
            }

            node.setRawWeather(getTdText(tds, colMap.get("weather")));
            node.setRawRaceNumber(getTdText(tds, colMap.get("raceNumber")));

            Integer raceIdx = colMap.get("raceName");
            if (raceIdx != null && raceIdx < tds.size()) {
                Element raceTd = tds.get(raceIdx);
                node.setRawRaceName(raceTd.text().trim());
                Element a = raceTd.select(TrainerSelectors.RACE_LINK).first();
                if (a != null) {
                    node.setRawRaceHref(a.attr("href"));
                }
            }

            node.setRawRunnerCount(getTdText(tds, colMap.get("runnerCount")));
            node.setRawGateNumber(getTdText(tds, colMap.get("gateNumber")));
            node.setRawHorseNumber(getTdText(tds, colMap.get("horseNumber")));
            node.setRawOdds(getTdText(tds, colMap.get("odds")));
            node.setRawPopularity(getTdText(tds, colMap.get("popularity")));
            node.setRawFinish(getTdText(tds, colMap.get("finish")));

            Integer horseIdx = colMap.get("horseName");
            if (horseIdx != null && horseIdx < tds.size()) {
                Element horseTd = tds.get(horseIdx);
                node.setRawHorseName(horseTd.text().trim());
                Element a = horseTd.select(TrainerSelectors.HORSE_LINK).first();
                if (a != null) {
                    node.setRawHorseHref(a.attr("href"));
                }
            }

            Integer jockeyIdx = colMap.get("jockey");
            if (jockeyIdx != null && jockeyIdx < tds.size()) {
                Element jockeyTd = tds.get(jockeyIdx);
                node.setRawJockeyName(jockeyTd.text().trim());
                Element a = jockeyTd.select(TrainerSelectors.JOCKEY_LINK).first();
                if (a != null) {
                    node.setRawJockeyHref(a.attr("href"));
                }
            }

            node.setRawWeightCarried(getTdText(tds, colMap.get("weightCarried")));
            node.setRawDistance(getTdText(tds, colMap.get("distance")));
            node.setRawTrackCondition(getTdText(tds, colMap.get("trackCondition")));
            node.setRawTime(getTdText(tds, colMap.get("time")));
            node.setRawMargin(getTdText(tds, colMap.get("margin")));
            node.setRawCornerPassingOrder(getTdText(tds, colMap.get("cornerPassingOrder")));
            node.setRawFinalFurlongTime(getTdText(tds, colMap.get("finalFurlongTime")));
            node.setRawHorseWeight(getTdText(tds, colMap.get("horseWeight")));

            Integer winnerIdx = colMap.get("winnerName");
            if (winnerIdx != null && winnerIdx < tds.size()) {
                Element winnerTd = tds.get(winnerIdx);
                node.setRawWinnerName(winnerTd.text().trim());
                Element a = winnerTd.select(TrainerSelectors.HORSE_LINK).first();
                if (a != null) {
                    node.setRawWinnerHref(a.attr("href"));
                }
            }

            node.setRawPrizeMoney(getTdText(tds, colMap.get("prizeMoney")));

            historyNodes.add(node);
        }

        logger.info("Parsed {} trainer race history rows.", historyNodes.size());
        return historyNodes;
    }

    private String getTdText(Elements tds, Integer index) {
        if (index == null || index < 0 || index >= tds.size()) {
            return null;
        }
        return tds.get(index).text().trim();
    }

    private void validateDocument(Document doc) {
        if (doc.text().contains("ただいまメンテナンス中です") || doc.text().contains("メンテナンス")) {
            throw new TrainerCrawlerException("Maintenance page detected.");
        }
    }

    private String normalizeJapanese(String text) {
        if (text == null) return "";
        return text
                .replace('\u3000', ' ')
                .replace('\u00a0', ' ')
                .replace('\u2002', ' ')
                .replace('\u2003', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }
}
