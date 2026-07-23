package com.trung.crawler.horse;

import com.trung.crawler.core.Parser;
import com.trung.exception.HorseCrawlerException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HorseParser implements Parser<HorseNode> {
    private static final Logger logger = LoggerFactory.getLogger(HorseParser.class);

    /** Matches /horse/2022102162/ or /horse/2022102162 (with or without trailing slash) */
    private static final Pattern HORSE_ID_PATTERN = Pattern.compile("/horse/(\\d+)/?");

    /**
     * The URL being crawled, injected by HorseCrawler before parse() is called.
     * Used as the primary source for horseId extraction.
     */
    private String currentUrl;

    public void setCurrentUrl(String currentUrl) {
        this.currentUrl = currentUrl;
    }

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

        // BUG 1 FIX: Prefer horseId from URL (canonical, always available)
        // DOM-based horseId (from 通算成績 link) is only a fallback
        resolveHorseId(horseNode.getProfileNode(), doc);

        return List.of(horseNode);
    }

    /**
     * Resolves Horse ID with priority:
     * 1. Extracted from currentUrl (most reliable — always present)
     * 2. Extracted from canonical <link rel="canonical"> in <head>
     * 3. Extracted from 通算成績 anchor in DOM (fallback, set by parseProfile)
     */
    private void resolveHorseId(HorseProfileNode profileNode, Document doc) {
        // Priority 1: from the URL that was navigated to
        if (currentUrl != null && !currentUrl.isBlank()) {
            Matcher m = HORSE_ID_PATTERN.matcher(currentUrl);
            if (m.find()) {
                profileNode.setHorseId(m.group(1));
                logger.debug("HorseId resolved from currentUrl: {}", profileNode.getHorseId());
                return;
            }
        }

        // Priority 2: canonical link tag
        Element canonical = doc.selectFirst("link[rel=canonical]");
        if (canonical != null) {
            String href = canonical.attr("href");
            Matcher m = HORSE_ID_PATTERN.matcher(href);
            if (m.find()) {
                profileNode.setHorseId(m.group(1));
                logger.debug("HorseId resolved from canonical link: {}", profileNode.getHorseId());
                return;
            }
        }

        // Priority 3: already set by parseProfile from 通算成績 anchor (do nothing)
        if (profileNode.getHorseId() != null && !profileNode.getHorseId().isBlank()) {
            logger.debug("HorseId resolved from 通算成績 DOM anchor: {}", profileNode.getHorseId());
        } else {
            logger.warn("HorseId could not be resolved. currentUrl={}", currentUrl);
        }
    }

    private void parseHeader(Document doc, HorseProfileNode profileNode) {
        Element titleBox = doc.select(HorseSelectors.HORSE_TITLE).first();
        if (titleBox != null) {
            Element h1 = titleBox.select("h1").first();
            if (h1 != null) {
                profileNode.setHorseName(h1.text().trim());
            }
        }

        Element txt01 = doc.select(".txt_01").first();
        if (txt01 != null) {
            String text = txt01.text().trim();
            profileNode.setRawSexAgeColor(text);
            logger.info("DEBUG Log 1 - rawSexAgeColor: '{}' (outerHtml: '{}')", text, txt01.outerHtml());
        } else {
            logger.info("DEBUG Log 1 - txt01 (.txt_01) element is NULL!");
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

            // BUG 2 FIX: Normalize th text to handle full-width spaces (\u3000),
            // non-breaking spaces (\u00a0), and other whitespace variants.
            String thText = normalizeJapanese(th.text());
            String tdText = td.text().trim();

            logger.debug("Profile row key='{}' value='{}'", thText, tdText);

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
                // Fallback: extract horseId from DOM link (will be overridden by resolveHorseId if currentUrl is set)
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
            logger.info("Race history table not found in HTML (horse may have no race history).");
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

        logger.info("Parsed {} race history rows.", raceHistoryNodes.size());
    }

    /**
     * Normalize Japanese text by replacing full-width spaces (\u3000), non-breaking spaces (\u00a0),
     * and other whitespace variants to regular space, then trim.
     * This ensures th labels like "馬\u3000主" or "馬\u00a0主" still match "馬主".
     */
    private String normalizeJapanese(String text) {
        if (text == null) return "";
        return text
                .replace('\u3000', ' ')   // ideographic space
                .replace('\u00a0', ' ')   // non-breaking space
                .replace('\u2002', ' ')   // en space
                .replace('\u2003', ' ')   // em space
                .replaceAll("\\s+", " ")  // collapse remaining
                .trim();
    }
}
