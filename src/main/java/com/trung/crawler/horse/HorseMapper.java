package com.trung.crawler.horse;

import com.trung.crawler.core.Mapper;
import com.trung.model.HorseInfo;
import com.trung.model.HorsePedigree;
import com.trung.model.HorseProfile;
import com.trung.model.HorseRaceHistory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HorseMapper implements Mapper<HorseNode, HorseInfo> {

    private static final Pattern TRAINER_ID_PATTERN = Pattern.compile("/trainer/(\\d+)/?");
    private static final Pattern OWNER_ID_PATTERN = Pattern.compile("/owner/(\\d+)/?");
    private static final Pattern BREEDER_ID_PATTERN = Pattern.compile("/breeder/(\\d+)/?");
    private static final Pattern HORSE_ID_PATTERN = Pattern.compile("/horse/(\\d+)/?");
    private static final Pattern RACE_ID_PATTERN = Pattern.compile("/race/(\\d{12})/?");
    private static final Pattern JOCKEY_ID_PATTERN = Pattern.compile("/jockey/(?:result/recent/)?([a-zA-Z0-9]+)/?");
    private static final Pattern MONEY_PATTERN = Pattern.compile("([\\d,]+(?:\\.\\d+)?)\\s*万円");
    private static final Pattern BIRTHDAY_PATTERN = Pattern.compile("(\\d{4})年(\\d{1,2})月(\\d{1,2})日");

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
        if (rawSexAgeColor != null && !rawSexAgeColor.isBlank()) {
            String[] parts = rawSexAgeColor.split("[\\s\\u3000]+");
            if (parts.length > 0) {
                String sexPart = parts[0];
                if (sexPart.startsWith("牡")) {
                    profile.setSex("MALE");
                } else if (sexPart.startsWith("牝")) {
                    profile.setSex("FEMALE");
                } else if (sexPart.startsWith("セ")) {
                    profile.setSex("GELDING");
                } else {
                    profile.setSex(sexPart);
                }

                // Extract age from sexPart e.g. "牡2歳" -> age = "2歳"
                Matcher ageMatcher = Pattern.compile("(\\d+歳)").matcher(sexPart);
                if (ageMatcher.find()) {
                    profile.setAge(ageMatcher.group(1));
                } else if (parts.length > 1 && parts[1].contains("歳")) {
                    profile.setAge(parts[1]);
                }
            }

            if (parts.length > 1 && !parts[1].contains("歳")) {
                profile.setCoatColor(parts[1]);
            } else if (parts.length > 2) {
                profile.setCoatColor(parts[2]);
            }
        }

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
