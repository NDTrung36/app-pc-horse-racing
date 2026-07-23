package com.trung.crawler.trainer;

import com.trung.crawler.core.Mapper;
import com.trung.model.TrainerInfo;
import com.trung.model.TrainerProfile;
import com.trung.model.TrainerRaceHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TrainerMapper implements Mapper<TrainerNode, TrainerInfo> {
    private static final Logger logger = LoggerFactory.getLogger(TrainerMapper.class);

    private static final Pattern TRAINER_ID_PATTERN = Pattern.compile("/trainer/(\\d+)/?");
    private static final Pattern HORSE_ID_PATTERN = Pattern.compile("/horse/(\\d+)/?");
    private static final Pattern RACE_ID_PATTERN = Pattern.compile("/race/(\\d{10,12})/?");
    private static final Pattern JOCKEY_ID_PATTERN = Pattern.compile("/jockey/(?:result/recent/)?([a-zA-Z0-9]+)/?");
    private static final Pattern MONEY_PATTERN = Pattern.compile("([\\d,]+(?:\\.\\d+)?)\\s*万円");
    private static final Pattern DATE_PATTERN = Pattern.compile("(\\d{4})[/年](\\d{1,2})[/月](\\d{1,2})日?");
    private static final Pattern WIN_COUNT_PATTERN = Pattern.compile("(\\d+)勝");
    private static final Pattern YEAR_PATTERN = Pattern.compile("(\\d{4})年?");

    @Override
    public TrainerInfo map(TrainerNode node) {
        if (node == null) {
            return null;
        }

        TrainerInfo info = new TrainerInfo();
        mapProfile(node.getProfileNode(), info.getProfile());
        mapRaceHistories(node.getRaceHistoryNodes(), info.getRaceHistories());

        return info;
    }

    public void mapProfile(TrainerProfileNode profileNode, TrainerProfile profile) {
        if (profileNode == null || profile == null) {
            return;
        }

        profile.setTrainerId(profileNode.getRawTrainerId());
        profile.setKanjiName(profileNode.getRawKanjiName());
        profile.setKatakanaName(profileNode.getRawKatakanaName());

        profile.setBirthday(parseDate(profileNode.getRawBirthday()));
        profile.setRegion(profileNode.getRawRegion());
        profile.setBirthplace(profileNode.getRawBirthplace());

        profile.setDebutYear(parseInteger(profileNode.getRawDebutYear(), YEAR_PATTERN));
        profile.setCareerWins(parseWins(profileNode.getRawCareerWins()));
        profile.setThisYearWins(parseWins(profileNode.getRawThisYearWins()));
        profile.setGradedWins(parseWins(profileNode.getRawGradedWins()));
        profile.setG1Wins(parseWins(profileNode.getRawG1Wins()));

        profile.setCareerEarnings(parseMoney(profileNode.getRawCareerEarnings()));
        profile.setThisYearEarnings(parseMoney(profileNode.getRawThisYearEarnings()));

        profile.setFirstWinRaceId(extractId(profileNode.getRawFirstWinRaceHref(), RACE_ID_PATTERN));
        profile.setFirstWinHorseId(extractId(profileNode.getRawFirstWinHorseHref(), HORSE_ID_PATTERN));
    }

    public void mapRaceHistories(List<TrainerRaceHistoryNode> historyNodes, List<TrainerRaceHistory> raceHistories) {
        if (historyNodes == null || raceHistories == null) {
            return;
        }

        for (TrainerRaceHistoryNode historyNode : historyNodes) {
            if (historyNode == null) {
                continue;
            }

            TrainerRaceHistory history = new TrainerRaceHistory();
            history.setDate(parseDate(historyNode.getRawDate()));
            history.setVenue(historyNode.getRawVenue());
            history.setWeather(historyNode.getRawWeather());
            history.setRaceNumber(parseSimpleInt(historyNode.getRawRaceNumber()));
            history.setRaceName(historyNode.getRawRaceName());
            history.setRaceId(extractId(historyNode.getRawRaceHref(), RACE_ID_PATTERN));

            if (history.getRaceId() == null) {
                history.setRaceId(extractId(historyNode.getRawVenueHref(), RACE_ID_PATTERN));
            }

            history.setRunnerCount(parseSimpleInt(historyNode.getRawRunnerCount()));
            history.setGateNumber(parseSimpleInt(historyNode.getRawGateNumber()));
            history.setHorseNumber(parseSimpleInt(historyNode.getRawHorseNumber()));
            history.setHorseId(extractId(historyNode.getRawHorseHref(), HORSE_ID_PATTERN));
            history.setHorseName(historyNode.getRawHorseName());

            history.setJockeyId(extractId(historyNode.getRawJockeyHref(), JOCKEY_ID_PATTERN));
            history.setJockeyName(historyNode.getRawJockeyName());
            history.setWeightCarried(parseBigDecimal(historyNode.getRawWeightCarried()));

            history.setDistance(historyNode.getRawDistance());
            history.setTrackCondition(historyNode.getRawTrackCondition());
            history.setFinish(historyNode.getRawFinish());
            history.setTime(historyNode.getRawTime());
            history.setMargin(historyNode.getRawMargin());
            history.setCornerPassingOrder(historyNode.getRawCornerPassingOrder());
            history.setFinalFurlongTime(historyNode.getRawFinalFurlongTime());
            history.setHorseWeight(historyNode.getRawHorseWeight());

            history.setWinnerId(extractId(historyNode.getRawWinnerHref(), HORSE_ID_PATTERN));
            history.setWinnerName(historyNode.getRawWinnerName());
            history.setPrizeMoney(parseMoney(historyNode.getRawPrizeMoney()));

            raceHistories.add(history);
        }
    }

    public LocalDate parseDate(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return null;
        }
        Matcher matcher = DATE_PATTERN.matcher(rawDate.trim());
        if (matcher.find()) {
            int year = Integer.parseInt(matcher.group(1));
            int month = Integer.parseInt(matcher.group(2));
            int day = Integer.parseInt(matcher.group(3));
            return LocalDate.of(year, month, day);
        }
        return null;
    }

    public BigDecimal parseMoney(String rawMoney) {
        if (rawMoney == null || rawMoney.isBlank()) {
            return null;
        }
        String text = rawMoney.trim();
        Pattern okuPattern = Pattern.compile("(\\d+)\\s*億");
        Pattern manPattern = Pattern.compile("([\\d,]+(?:\\.\\d+)?)\\s*万円");

        long totalYen = 0;
        boolean found = false;

        Matcher okuMatcher = okuPattern.matcher(text);
        while (okuMatcher.find()) {
            totalYen += Long.parseLong(okuMatcher.group(1)) * 100_000_000L;
            found = true;
        }

        Matcher manMatcher = manPattern.matcher(text);
        while (manMatcher.find()) {
            double val = Double.parseDouble(manMatcher.group(1).replace(",", ""));
            totalYen += (long) (val * 10_000);
            found = true;
        }

        if (found) {
            return BigDecimal.valueOf(totalYen);
        }

        try {
            String clean = text.replaceAll("[^0-9.]", "");
            if (!clean.isBlank()) {
                return new BigDecimal(clean);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public Integer parseWins(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String cleaned = text.replaceAll("[\\(（][^\\)）]*[\\)）]", "");
        Matcher matcher = WIN_COUNT_PATTERN.matcher(cleaned);
        int totalWins = 0;
        boolean foundAny = false;
        while (matcher.find()) {
            totalWins += Integer.parseInt(matcher.group(1));
            foundAny = true;
        }
        if (foundAny) {
            return totalWins;
        }
        return parseSimpleInt(text);
    }

    public Integer parseInteger(String text, Pattern pattern) {
        if (text == null || text.isBlank()) {
            return null;
        }
        Matcher matcher = pattern.matcher(text.trim());
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return parseSimpleInt(text);
    }

    public Integer parseSimpleInt(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            String digits = text.replaceAll("[^0-9]", "");
            if (!digits.isBlank()) {
                return Integer.parseInt(digits);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public BigDecimal parseBigDecimal(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            String clean = text.replaceAll("[^0-9.]", "");
            if (!clean.isBlank()) {
                return new BigDecimal(clean);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public String extractId(String href, Pattern pattern) {
        if (href == null || href.isBlank()) {
            return null;
        }
        Matcher matcher = pattern.matcher(href);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
