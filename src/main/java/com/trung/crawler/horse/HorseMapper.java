package com.trung.crawler.horse;

import com.trung.crawler.core.Mapper;
import com.trung.model.HorseInfo;
import com.trung.model.HorsePedigree;
import com.trung.model.HorseProfile;
import com.trung.model.HorseRaceHistory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HorseMapper implements Mapper<HorseNode, HorseInfo> {
    private static final Logger logger = LoggerFactory.getLogger(HorseMapper.class);

    private static final Pattern TRAINER_ID_PATTERN = Pattern.compile("/trainer/(\\d+)/?");
    private static final Pattern OWNER_ID_PATTERN = Pattern.compile("/owner/(\\d+)/?");
    private static final Pattern BREEDER_ID_PATTERN = Pattern.compile("/breeder/(\\d+)/?");
    private static final Pattern HORSE_ID_PATTERN = Pattern.compile("/horse/(\\d+)/?");
    private static final Pattern RACE_ID_PATTERN = Pattern.compile("/race/(\\d{12})/?");
    private static final Pattern JOCKEY_ID_PATTERN = Pattern.compile("/jockey/(?:result/recent/)?([a-zA-Z0-9]+)/?");
    private static final Pattern MONEY_PATTERN = Pattern.compile("([\\d,]+(?:\\.\\d+)?)\\s*万円");
    private static final Pattern BIRTHDAY_PATTERN = Pattern.compile("(\\d{4})年(\\d{1,2})月(\\d{1,2})日");

    private static final Pattern AGE_PATTERN = Pattern.compile("(\\d+歳)");
    private static final Pattern COAT_COLOR_PATTERN = Pattern.compile("(栃栗毛|黒鹿毛|青鹿毛|鹿毛|栗毛|青毛|芦毛|白毛)");

    @Override
    public HorseInfo map(HorseNode node) {
        if (node == null) {
            return null;
        }

        HorseInfo horseInfo = new HorseInfo();
        mapProfile(node.getProfileNode(), horseInfo.getProfile());
        mapPedigree(node.getPedigreeNode(), horseInfo.getPedigree());
        mapRaceHistories(node.getRaceHistoryNodes(), horseInfo.getRaceHistories());

        return horseInfo;
    }

    private void mapProfile(HorseProfileNode profileNode, HorseProfile profile) {
        if (profileNode == null) {
            return;
        }

        profile.setHorseId(profileNode.getHorseId());
        profile.setHorseName(profileNode.getHorseName());
        profile.setOrigin(profileNode.getRawOrigin());
        profile.setAuctionPrice(profileNode.getRawAuctionPrice());
        profile.setCareer(profileNode.getRawCareer());

        // Sex, Age, CoatColor
        String rawSexAgeColor = profileNode.getRawSexAgeColor();
        profile.setSex(mapSex(rawSexAgeColor));
        profile.setAge(mapAge(rawSexAgeColor));
        profile.setCoatColor(mapCoatColor(rawSexAgeColor));

        // Birthday
        profile.setBirthday(parseDate(profileNode.getRawBirthday()));

        // Trainer
        profile.setTrainerId(extractId(profileNode.getRawTrainerHref(), TRAINER_ID_PATTERN));
        profile.setTrainerName(cleanTrainerName(profileNode.getRawTrainerText()));

        // Owner
        profile.setOwnerId(extractId(profileNode.getRawOwnerHref(), OWNER_ID_PATTERN));
        profile.setOwnerName(profileNode.getRawOwnerText());

        // Breeder
        profile.setBreederId(extractId(profileNode.getRawBreederHref(), BREEDER_ID_PATTERN));
        profile.setBreederName(profileNode.getRawBreederText());

        // Money
        profile.setJraEarnings(parseMoney(profileNode.getRawJraEarnings()));
        profile.setNarEarnings(parseMoney(profileNode.getRawNarEarnings()));
    }

    public String mapSex(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        if (raw.contains("牝")) {
            return "FEMALE";
        }
        if (raw.contains("牡")) {
            return "MALE";
        }
        if (raw.contains("セン") || raw.contains("セ")) {
            return "GELDING";
        }
        return null;
    }

    public String mapAge(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        Matcher matcher = AGE_PATTERN.matcher(raw);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    public String mapCoatColor(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        Matcher matcher = COAT_COLOR_PATTERN.matcher(raw);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private void mapPedigree(HorsePedigreeNode pedigreeNode, HorsePedigree pedigree) {
        if (pedigreeNode == null) {
            return;
        }

        pedigree.setSire(pedigreeNode.getSire());
        pedigree.setDam(pedigreeNode.getDam());
        pedigree.setGrandsire(pedigreeNode.getGrandsire());
        pedigree.setGranddam(pedigreeNode.getGranddam());
        pedigree.setMaternalGrandsire(pedigreeNode.getMaternalGrandsire());
        pedigree.setMaternalGranddam(pedigreeNode.getMaternalGranddam());
    }

    private void mapRaceHistories(List<HorseRaceHistoryNode> historyNodes, List<HorseRaceHistory> raceHistories) {
        if (historyNodes == null) {
            return;
        }

        for (HorseRaceHistoryNode historyNode : historyNodes) {
            if (historyNode == null) {
                continue;
            }

            HorseRaceHistory history = new HorseRaceHistory();
            history.setRaceId(extractId(historyNode.getRawRaceHref(), RACE_ID_PATTERN));
            history.setRaceName(historyNode.getRawRaceName());
            history.setDate(parseRaceDate(historyNode.getRawDate()));
            history.setFinish(historyNode.getRawFinish());
            history.setJockeyId(extractId(historyNode.getRawJockeyHref(), JOCKEY_ID_PATTERN));
            history.setJockeyName(historyNode.getRawJockeyName());
            history.setDistance(historyNode.getRawDistance());
            history.setTrackCondition(historyNode.getRawTrackCondition());
            history.setTime(historyNode.getRawTime());

            raceHistories.add(history);
        }
    }

    public LocalDate parseDate(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return null;
        }
        Matcher matcher = BIRTHDAY_PATTERN.matcher(rawDate);
        if (matcher.find()) {
            int year = Integer.parseInt(matcher.group(1));
            int month = Integer.parseInt(matcher.group(2));
            int day = Integer.parseInt(matcher.group(3));
            return LocalDate.of(year, month, day);
        }
        return null;
    }

    public LocalDate parseRaceDate(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return null;
        }
        String cleanDate = rawDate.replaceAll("[^0-9/.-]", "");
        if (cleanDate.contains("/")) {
            String[] parts = cleanDate.split("/");
            if (parts.length == 3) {
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                int day = Integer.parseInt(parts[2]);
                return LocalDate.of(year, month, day);
            }
        } else if (cleanDate.length() == 8) {
            int year = Integer.parseInt(cleanDate.substring(0, 4));
            int month = Integer.parseInt(cleanDate.substring(4, 6));
            int day = Integer.parseInt(cleanDate.substring(6, 8));
            return LocalDate.of(year, month, day);
        }
        return null;
    }

    public BigDecimal parseMoney(String rawMoney) {
        if (rawMoney == null || rawMoney.isBlank()) {
            return null;
        }
        Matcher matcher = MONEY_PATTERN.matcher(rawMoney);
        if (matcher.find()) {
            String numberStr = matcher.group(1).replace(",", "");
            BigDecimal valInMan = new BigDecimal(numberStr);
            return valInMan.multiply(BigDecimal.valueOf(10000));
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

    private String cleanTrainerName(String rawTrainerText) {
        if (rawTrainerText == null || rawTrainerText.isBlank()) {
            return null;
        }
        return rawTrainerText.replaceAll("\\s*\\([^)]*\\)", "").trim();
    }
}
