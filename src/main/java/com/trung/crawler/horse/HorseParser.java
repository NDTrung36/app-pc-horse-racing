package com.trung.crawler.horse;

import com.trung.crawler.core.Parser;
import com.trung.exception.HorseCrawlerException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HorseParser implements Parser<HorseNode> {
    private static final Pattern HORSE_ID_PATTERN = Pattern.compile("/horse/(\\d{10})/?");

    @Override
    public List<HorseNode> parse(String html) {
        if (html == null || html.isBlank()) {
            throw new HorseCrawlerException("HTML content cannot be null or empty.");
        }

        if (html.contains("ただいまメンテナンス中です") || html.contains("メンテナンス")) {
            throw new HorseCrawlerException("Maintenance page detected.");
        }

        Document doc = Jsoup.parse(html);
        if (doc.select(HorseSelectors.BODY).first() == null) {
            throw new HorseCrawlerException("Invalid Horse Detail page: body#horse_detail not found.");
        }

        HorseNode horseNode = new HorseNode();
        parseHeader(doc, horseNode.getProfileNode());
        parseProfile(doc, horseNode.getProfileNode());
        parsePedigree(doc, horseNode.getPedigreeNode());
        parseRaceHistory(doc, horseNode.getRaceHistoryNodes());

        return List.of(horseNode);
    }

    private void parseHeader(Document doc, HorseProfileNode profileNode) {
        Element titleBox = doc.select(HorseSelectors.HORSE_TITLE).first();
        if (titleBox != null) {
            Element h1 = titleBox.select("h1").first();
            if (h1 != null) {
                profileNode.setHorseName(h1.text().trim());
            }

            Element txt01 = titleBox.select(".txt_01").first();
            if (txt01 != null) {
                profileNode.setRawSexAgeColor(txt01.text().trim());
            }
        }
    }

    private void parseProfile(Document doc, HorseProfileNode profileNode) {
        Element profTable = doc.select(HorseSelectors.PROFILE_TABLE).first();
        if (profTable == null) {
            return;
        }

        Elements rows = profTable.select("tr");
        for (Element tr : rows) {
            Element th = tr.select("th").first();
            Element td = tr.select("td").first();
            if (th == null || td == null) {
                continue;
            }

            String thText = th.text().trim();
            String tdText = td.text().trim();

            if (thText.contains("生年月日")) {
                profileNode.setRawBirthday(tdText);
            } else if (thText.contains("調教師")) {
                profileNode.setRawTrainerText(tdText);
                Element a = td.select(HorseSelectors.TRAINER_LINK).first();
                if (a != null) {
                    profileNode.setRawTrainerHref(a.attr("href"));
                }
            } else if (thText.contains("馬主")) {
                profileNode.setRawOwnerText(tdText);
                Element a = td.select(HorseSelectors.OWNER_LINK).first();
                if (a != null) {
                    profileNode.setRawOwnerHref(a.attr("href"));
                }
            } else if (thText.contains("生産者")) {
                profileNode.setRawBreederText(tdText);
                Element a = td.select(HorseSelectors.BREEDER_LINK).first();
                if (a != null) {
                    profileNode.setRawBreederHref(a.attr("href"));
                }
            } else if (thText.contains("産地")) {
                profileNode.setRawOrigin(tdText);
            } else if (thText.contains("セリ取引価格")) {
                profileNode.setRawAuctionPrice(tdText);
            } else if (thText.contains("獲得賞金") && thText.contains("中央")) {
                profileNode.setRawJraEarnings(tdText);
            } else if (thText.contains("獲得賞金") && thText.contains("地方")) {
                profileNode.setRawNarEarnings(tdText);
            } else if (thText.contains("通算成績")) {
                profileNode.setRawCareer(tdText);
                Element a = td.select("a[href*='/horse/']").first();
                if (a != null) {
                    Matcher m = HORSE_ID_PATTERN.matcher(a.attr("href"));
                    if (m.find()) {
                        profileNode.setHorseId(m.group(1));
                    }
                }
            }
        }
    }

    private void parsePedigree(Document doc, HorsePedigreeNode pedigreeNode) {
        Element bloodTable = doc.select(HorseSelectors.PEDIGREE_TABLE).first();
        if (bloodTable == null) {
            return;
        }

        Elements trs = bloodTable.select("tr");
        if (trs.size() >= 4) {
            // Row 0: Sire (b_ml) + Grandsire
            Elements row0Tds = trs.get(0).select("td");
            if (!row0Tds.isEmpty()) {
                pedigreeNode.setSire(row0Tds.get(0).text().trim());
            }
            if (row0Tds.size() > 1) {
                pedigreeNode.setGrandsire(row0Tds.get(1).text().trim());
            }

            // Row 1: Granddam
            Elements row1Tds = trs.get(1).select("td");
            if (!row1Tds.isEmpty()) {
                pedigreeNode.setGranddam(row1Tds.get(0).text().trim());
            }

            // Row 2: Dam (b_fml) + Maternal Grandsire
            Elements row2Tds = trs.get(2).select("td");
            if (!row2Tds.isEmpty()) {
                pedigreeNode.setDam(row2Tds.get(0).text().trim());
            }
            if (row2Tds.size() > 1) {
                pedigreeNode.setMaternalGrandsire(row2Tds.get(1).text().trim());
            }

            // Row 3: Maternal Granddam
            Elements row3Tds = trs.get(3).select("td");
            if (!row3Tds.isEmpty()) {
                pedigreeNode.setMaternalGranddam(row3Tds.get(0).text().trim());
            }
        }
    }

    private void parseRaceHistory(Document doc, List<HorseRaceHistoryNode> raceHistoryNodes) {
        Element raceTable = doc.select(HorseSelectors.RACE_HISTORY_TABLE).first();
        if (raceTable == null) {
            return;
        }

        Elements ths = raceTable.select("thead tr th");
        int dateCol = -1;
        int raceNameCol = -1;
        int finishCol = -1;
        int jockeyCol = -1;
        int distanceCol = -1;
        int trackCondCol = -1;
        int timeCol = -1;

        for (int i = 0; i < ths.size(); i++) {
            String text = ths.get(i).text().trim();
            if (text.contains("日付")) dateCol = i;
            else if (text.contains("レース名")) raceNameCol = i;
            else if (text.contains("着順")) finishCol = i;
            else if (text.contains("騎手")) jockeyCol = i;
            else if (text.contains("距離")) distanceCol = i;
            else if (text.contains("馬場") && !text.contains("指数")) trackCondCol = i;
            else if (text.contains("タイム") && !text.contains("指数")) timeCol = i;
        }

        Elements trs = raceTable.select("tbody tr");
        for (Element tr : trs) {
            Elements tds = tr.select("td");
            if (tds.isEmpty()) {
                continue;
            }

            HorseRaceHistoryNode node = new HorseRaceHistoryNode();

            if (dateCol != -1 && dateCol < tds.size()) {
                node.setRawDate(tds.get(dateCol).text().trim());
            }
            if (raceNameCol != -1 && raceNameCol < tds.size()) {
                Element raceTd = tds.get(raceNameCol);
                node.setRawRaceName(raceTd.text().trim());
                Element a = raceTd.select("a[href*='/race/']").first();
                if (a != null) {
                    node.setRawRaceHref(a.attr("href"));
                }
            }
            if (finishCol != -1 && finishCol < tds.size()) {
                node.setRawFinish(tds.get(finishCol).text().trim());
            }
            if (jockeyCol != -1 && jockeyCol < tds.size()) {
                Element jockeyTd = tds.get(jockeyCol);
                node.setRawJockeyName(jockeyTd.text().trim());
                Element a = jockeyTd.select("a[href*='/jockey/']").first();
                if (a != null) {
                    node.setRawJockeyHref(a.attr("href"));
                }
            }
            if (distanceCol != -1 && distanceCol < tds.size()) {
                node.setRawDistance(tds.get(distanceCol).text().trim());
            }
            if (trackCondCol != -1 && trackCondCol < tds.size()) {
                node.setRawTrackCondition(tds.get(trackCondCol).text().trim());
            }
            if (timeCol != -1 && timeCol < tds.size()) {
                node.setRawTime(tds.get(timeCol).text().trim());
            }

            raceHistoryNodes.add(node);
        }
    }
}
