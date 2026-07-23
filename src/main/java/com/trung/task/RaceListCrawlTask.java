package com.trung.task;

import com.trung.config.CrawlConfiguration;
import com.trung.controller.MainController;
import com.trung.crawler.horse.HorseCrawler;
import com.trung.crawler.horse.HorseMapper;
import com.trung.crawler.horse.HorseParser;
import com.trung.crawler.race.RaceCrawler;
import com.trung.crawler.race.RaceMapper;
import com.trung.crawler.race.RaceParser;
import com.trung.crawler.race_list.RaceListCrawler;
import com.trung.crawler.race_list.RaceListMapper;
import com.trung.crawler.race_list.RaceListParser;
import com.trung.crawler.trainer.TrainerCrawler;
import com.trung.crawler.trainer.TrainerMapper;
import com.trung.crawler.trainer.TrainerParser;
import com.trung.model.CornerInfo;
import com.trung.model.HorseInfo;
import com.trung.model.HorsePedigree;
import com.trung.model.HorseProfile;
import com.trung.model.HorseRaceHistory;
import com.trung.model.RaceInfo;
import com.trung.model.RaceListInfo;
import com.trung.model.RaceResultRow;
import com.trung.model.RaceSummaryInfo;
import com.trung.model.RefundInfo;
import com.trung.model.TrainerInfo;
import com.trung.model.TrainerProfile;
import com.trung.model.TrainerRaceHistory;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RaceListCrawlTask {
    private static final Logger logger = LoggerFactory.getLogger(RaceListCrawlTask.class);
    private static final String SECTION_SEPARATOR = "==================================================";
    private static final String ITEM_SEPARATOR = "----------------------------------------";
    private static final double RACE_STAGE_START = 0.20;
    private static final double RACE_STAGE_SPAN = 0.30;
    private static final double HORSE_STAGE_START = 0.50;
    private static final double HORSE_STAGE_SPAN = 0.25;
    private static final double TRAINER_STAGE_START = 0.75;
    private static final double TRAINER_STAGE_SPAN = 0.25;

    private final MainController controller;
    private final RaceListCrawler raceListCrawler;
    private final RaceCrawler raceCrawler;
    private final HorseCrawler horseCrawler;
    private final TrainerCrawler trainerCrawler;
    private final CrawlExecutionGate gate;

    public RaceListCrawlTask(MainController controller, WebDriver driver, BrowserManager browserManager,
                             WaitUtil waitUtil, CrawlExecutionGate gate) {
        this.controller = controller;
        this.raceListCrawler = new RaceListCrawler(driver, browserManager, waitUtil, new RaceListParser(), new RaceListMapper());
        this.raceCrawler = new RaceCrawler(driver, browserManager, waitUtil, new RaceParser(), new RaceMapper());
        this.horseCrawler = new HorseCrawler(driver, browserManager, waitUtil, new HorseParser(), new HorseMapper());
        this.trainerCrawler = new TrainerCrawler(driver, browserManager, waitUtil, new TrainerParser(), new TrainerMapper());
        this.gate = gate;
    }

    public void crawl(List<RaceListInfo> raceListInfos) {
        if (raceListInfos == null || raceListInfos.isEmpty()) {
            logger.info("No race list entries to crawl.");
            return;
        }

        List<RaceSummaryInfo> allSummaries = new ArrayList<>();
        Set<String> uniqueRaceIds = new HashSet<>();

        controller.updateStatus("Loading Race List");
        for (int venueIndex = 0; venueIndex < raceListInfos.size(); venueIndex++) {
            if (!awaitNextCheckpoint()) {
                return;
            }

            RaceListInfo venueInfo = raceListInfos.get(venueIndex);
            if (venueInfo == null) {
                continue;
            }

            String venueName = venueInfo.getRacetrackName() != null ? venueInfo.getRacetrackName() : "";
            controller.appendLog("Opening Race List");
            controller.appendLog(venueName);

            try {
                List<RaceSummaryInfo> venueSummaries = raceListCrawler.crawl(venueInfo);
                if (venueSummaries != null) {
                    if (CrawlConfiguration.DEVELOPMENT_MODE && venueSummaries.size() > CrawlConfiguration.MAX_RACE_LIST_ITEMS) {
                        logger.info("RaceList limit reached ({}). Remaining race summaries skipped.", CrawlConfiguration.MAX_RACE_LIST_ITEMS);
                        controller.appendLog("RaceList limit reached (" + CrawlConfiguration.MAX_RACE_LIST_ITEMS + "). Remaining race summaries skipped.");
                        venueSummaries = venueSummaries.subList(0, CrawlConfiguration.MAX_RACE_LIST_ITEMS);
                    }
                    for (RaceSummaryInfo summary : venueSummaries) {
                        if (summary != null && summary.getRaceId() != null && uniqueRaceIds.add(summary.getRaceId())) {
                            allSummaries.add(summary);
                        }
                    }
                }
                controller.appendLog("Completed Venue");
            } catch (Exception e) {
                if (gate.isStopRequested()) {
                    return;
                }
                String reason = resolveErrorMessage(e);
                logger.warn("Skipping Race List [{}] due to error: {}", venueName, reason, e);
                controller.appendLog("WARN");
                controller.appendLog("Skipping Race List");
                controller.appendLog(venueName);
                controller.appendLog("Reason:");
                controller.appendLog(reason);
            }
        }

        if (CrawlConfiguration.DEVELOPMENT_MODE && allSummaries.size() > CrawlConfiguration.MAX_RACE_ITEMS) {
            logger.info("Race limit reached ({}). Remaining races skipped.", CrawlConfiguration.MAX_RACE_ITEMS);
            controller.appendLog("Race limit reached (" + CrawlConfiguration.MAX_RACE_ITEMS + "). Remaining races skipped.");
            allSummaries = new ArrayList<>(allSummaries.subList(0, CrawlConfiguration.MAX_RACE_ITEMS));
        }

        int totalRaces = allSummaries.size();
        controller.updateStatus("Found " + totalRaces + " Race");
        controller.appendLog("Found " + totalRaces + " Race");

        if (totalRaces == 0) {
            return;
        }

        List<RaceInfo> crawledRaces = new ArrayList<>();
        for (int i = 0; i < totalRaces; i++) {
            if (!awaitNextCheckpoint()) {
                return;
            }

            RaceSummaryInfo summary = allSummaries.get(i);
            RaceInfo raceInfo = crawlSingleRace(summary, i, totalRaces);
            if (raceInfo != null) {
                crawledRaces.add(raceInfo);
            }

            if (gate.isStopRequested()) {
                return;
            }
        }

        // Collect unique Horse URLs from crawled races
        Set<String> uniqueHorseUrls = new LinkedHashSet<>();
        for (RaceInfo raceInfo : crawledRaces) {
            if (raceInfo.getResultRows() != null) {
                for (RaceResultRow row : raceInfo.getResultRows()) {
                    if (row != null && row.getHorseUrl() != null && !row.getHorseUrl().isBlank()) {
                        uniqueHorseUrls.add(row.getHorseUrl());
                    }
                }
            }
        }

        List<String> horseUrls = new ArrayList<>(uniqueHorseUrls);
        if (CrawlConfiguration.DEVELOPMENT_MODE && horseUrls.size() > CrawlConfiguration.MAX_HORSE_ITEMS) {
            logger.info("Horse limit reached ({}). Remaining horses skipped.", CrawlConfiguration.MAX_HORSE_ITEMS);
            controller.appendLog("Horse limit reached (" + CrawlConfiguration.MAX_HORSE_ITEMS + "). Remaining horses skipped.");
            horseUrls = new ArrayList<>(horseUrls.subList(0, CrawlConfiguration.MAX_HORSE_ITEMS));
        }

        int totalHorses = horseUrls.size();
        controller.updateStatus("Found " + totalHorses + " Horse");
        controller.appendLog("Found " + totalHorses + " Horse");

        if (totalHorses == 0) {
            return;
        }

        List<HorseInfo> crawledHorses = new ArrayList<>();
        for (int i = 0; i < totalHorses; i++) {
            if (!awaitNextCheckpoint()) {
                return;
            }

            String horseUrl = horseUrls.get(i);
            HorseInfo horseInfo = crawlSingleHorse(horseUrl, i, totalHorses);
            if (horseInfo != null) {
                crawledHorses.add(horseInfo);
            }

            if (gate.isStopRequested()) {
                return;
            }
        }

        // Collect unique Trainer IDs from crawled horses (ONLY from HorseInfo.profile.trainerId)
        Set<String> uniqueTrainerIds = new LinkedHashSet<>();
        for (HorseInfo horseInfo : crawledHorses) {
            if (horseInfo != null && horseInfo.getProfile() != null) {
                String trainerId = horseInfo.getProfile().getTrainerId();
                if (trainerId != null && !trainerId.isBlank()) {
                    uniqueTrainerIds.add(trainerId.trim());
                }
            }
        }

        List<String> trainerIds = new ArrayList<>(uniqueTrainerIds);
        if (CrawlConfiguration.DEVELOPMENT_MODE && trainerIds.size() > CrawlConfiguration.MAX_TRAINER_ITEMS) {
            logger.info("Trainer limit reached ({}). Remaining trainers skipped.", CrawlConfiguration.MAX_TRAINER_ITEMS);
            controller.appendLog("Trainer limit reached (" + CrawlConfiguration.MAX_TRAINER_ITEMS + "). Remaining trainers skipped.");
            trainerIds = new ArrayList<>(trainerIds.subList(0, CrawlConfiguration.MAX_TRAINER_ITEMS));
        }

        int totalTrainers = trainerIds.size();
        controller.updateStatus("Found " + totalTrainers + " Trainer");
        controller.appendLog("Found " + totalTrainers + " Trainer");

        if (totalTrainers == 0) {
            return;
        }

        for (int i = 0; i < totalTrainers; i++) {
            if (!awaitNextCheckpoint()) {
                return;
            }

            String trainerId = trainerIds.get(i);
            crawlSingleTrainer(trainerId, i, totalTrainers);

            if (gate.isStopRequested()) {
                return;
            }
        }
    }

    private RaceInfo crawlSingleRace(RaceSummaryInfo summary, int raceIndex, int totalRaces) {
        String raceName = summary.getRaceName() != null ? summary.getRaceName() : "Race";
        int currentRaceNum = raceIndex + 1;
        String statusProgress = "Loading Race Detail (" + currentRaceNum + " / " + totalRaces + ")";

        controller.updateStatus(statusProgress);
        controller.appendLog("Opening Race Detail...");
        controller.appendLog("Waiting Result Table...");

        try {
            controller.updateStatus("Parsing Race");
            controller.appendLog("Parsing Race...");

            RaceInfo raceInfo = raceCrawler.crawl(summary);
            if (!awaitNextCheckpoint()) {
                return null;
            }

            controller.appendLog("Parsed RaceInfo");
            logRaceInfoBlock(raceInfo, currentRaceNum, totalRaces);
            controller.appendLog("Completed Race");

            logger.info("Successfully crawled race: {}/{} [{}]", currentRaceNum, totalRaces, raceInfo.getRaceId());
            return raceInfo;
        } catch (Exception e) {
            if (gate.isStopRequested()) {
                return null;
            }
            String reason = resolveErrorMessage(e);
            logger.warn("Skipping Race [{}] due to error: {}", raceName, reason, e);
            controller.appendLog("WARN");
            controller.appendLog("Skipping Race");
            controller.appendLog(raceName);
            controller.appendLog("Reason:");
            controller.appendLog(reason);
            return null;
        } finally {
            if (!gate.isStopRequested()) {
                double progress = progressForRace(raceIndex, totalRaces);
                controller.updateProgress(progress);
            }
        }
    }

    private HorseInfo crawlSingleHorse(String horseUrl, int horseIndex, int totalHorses) {
        int currentHorseNum = horseIndex + 1;
        String statusProgress = "Loading Horse Detail (" + currentHorseNum + " / " + totalHorses + ")";

        controller.updateStatus(statusProgress);
        controller.appendLog("Opening Horse Detail...");
        controller.appendLog("Waiting Profile Table...");
        controller.appendLog("Waiting Race History...");
        controller.appendLog("Waiting Pedigree...");

        try {
            controller.updateStatus("Parsing Horse");
            controller.appendLog("Parsing Horse...");

            HorseInfo horseInfo = horseCrawler.crawlHorse(horseUrl);
            if (!awaitNextCheckpoint()) {
                return null;
            }

            controller.updateStatus("Mapping Horse");
            controller.appendLog("Mapped HorseInfo");

            logHorseInfoBlock(horseInfo, currentHorseNum, totalHorses);

            controller.updateStatus("Completed Horse");
            controller.appendLog("Completed Horse");

            logger.info("Successfully crawled horse: {}/{} [{}]", currentHorseNum, totalHorses, horseUrl);
            return horseInfo;
        } catch (Exception e) {
            if (gate.isStopRequested()) {
                return null;
            }
            String reason = resolveErrorMessage(e);
            logger.warn("Skipping Horse [{}] due to error: {}", horseUrl, reason, e);
            controller.appendLog("WARN");
            controller.appendLog("Skipping Horse");
            controller.appendLog(horseUrl);
            controller.appendLog("Reason:");
            controller.appendLog(reason);
            return null;
        } finally {
            if (!gate.isStopRequested()) {
                double progress = progressForHorse(horseIndex, totalHorses);
                controller.updateProgress(progress);
            }
        }
    }

    private void crawlSingleTrainer(String trainerId, int trainerIndex, int totalTrainers) {
        int currentTrainerNum = trainerIndex + 1;
        String statusProgress = "Loading Trainer Detail (" + currentTrainerNum + " / " + totalTrainers + ")";

        controller.updateStatus(statusProgress);
        controller.appendLog("Opening Trainer Detail...");
        controller.appendLog("Waiting Profile Table...");
        controller.appendLog("Waiting Race History...");

        try {
            controller.updateStatus("Parsing Trainer");
            controller.appendLog("Parsing Trainer...");

            TrainerInfo trainerInfo = trainerCrawler.crawlTrainer(trainerId);
            if (!awaitNextCheckpoint()) {
                return;
            }

            controller.updateStatus("Mapping Trainer");
            controller.appendLog("Mapped TrainerInfo");

            logTrainerInfoBlock(trainerInfo, currentTrainerNum, totalTrainers);

            controller.updateStatus("Completed Trainer");
            controller.appendLog("Completed Trainer");

            logger.info("Successfully crawled trainer: {}/{} [{}]", currentTrainerNum, totalTrainers, trainerId);
        } catch (Exception e) {
            if (gate.isStopRequested()) {
                return;
            }
            String reason = resolveErrorMessage(e);
            logger.warn("Skipping Trainer [{}] due to error: {}", trainerId, reason, e);
            controller.appendLog("WARN");
            controller.appendLog("Skipping Trainer");
            controller.appendLog(trainerId);
            controller.appendLog("Reason:");
            controller.appendLog(reason);
        } finally {
            if (!gate.isStopRequested()) {
                double progress = progressForTrainer(trainerIndex, totalTrainers);
                controller.updateProgress(progress);
            }
        }
    }

    private void logRaceInfoBlock(RaceInfo raceInfo, int currentRaceNum, int totalRaces) {
        if (raceInfo == null) {
            return;
        }

        controller.appendLog(SECTION_SEPARATOR);
        controller.appendLog("Race " + currentRaceNum + " / " + totalRaces);
        controller.appendLog(SECTION_SEPARATOR);

        controller.appendLog("Race ID");
        controller.appendLog(safeText(raceInfo.getRaceId()));

        controller.appendLog("Race Name");
        controller.appendLog(safeText(raceInfo.getRaceName()));

        controller.appendLog("Surface");
        controller.appendLog(safeText(raceInfo.getSurface()));

        controller.appendLog("Distance");
        controller.appendLog(raceInfo.getDistance() != null ? raceInfo.getDistance() + "m" : "");

        controller.appendLog("Weather");
        controller.appendLog(safeText(raceInfo.getWeather()));

        controller.appendLog("Track");
        controller.appendLog(safeText(raceInfo.getTrackCondition()));

        controller.appendLog("Status");
        controller.appendLog(safeText(raceInfo.getStatus()));

        controller.appendLog("Horse Count");
        controller.appendLog(raceInfo.getHorseCount() != null ? String.valueOf(raceInfo.getHorseCount()) : "");

        // Results Section (Tabular format)
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Results");
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Finish | Horse | Jockey | Time | Odds");
        List<RaceResultRow> results = raceInfo.getResultRows();
        if (results != null && !results.isEmpty()) {
            for (RaceResultRow row : results) {
                if (row != null) {
                    controller.appendLog(String.format("%s | %s | %s | %s | %s",
                            safeText(row.getFinishPosition()),
                            safeText(row.getHorseName()),
                            safeText(row.getJockeyName()),
                            safeText(row.getTime()),
                            safeText(row.getOdds())
                    ));
                }
            }
        }

        // Refund Section (Tabular format)
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Refund");
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Type | Numbers | Payout | Popularity");
        List<RefundInfo> refunds = raceInfo.getRefundInfos();
        if (refunds != null && !refunds.isEmpty()) {
            for (RefundInfo ref : refunds) {
                if (ref != null) {
                    String payoutStr = ref.getPayoutAmount() != null ? ref.getPayoutAmount().toPlainString() : "";
                    controller.appendLog(String.format("%s | %s | %s | %s",
                            safeText(ref.getTicketType()),
                            safeText(ref.getHorseNumbers()),
                            payoutStr,
                            safeText(ref.getPopularityRank())
                    ));
                }
            }
        }

        // Corner Section (Tabular format)
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Corner");
        controller.appendLog(ITEM_SEPARATOR);
        List<CornerInfo> corners = raceInfo.getCornerInfos();
        if (corners != null && !corners.isEmpty()) {
            for (CornerInfo corner : corners) {
                if (corner != null) {
                    controller.appendLog(String.format("%s | %s",
                            safeText(corner.getCornerName()),
                            safeText(corner.getPassingOrder())
                    ));
                }
            }
        }

        controller.appendLog(SECTION_SEPARATOR);
        controller.appendLog("Race Finished");
        controller.appendLog(SECTION_SEPARATOR);
    }

    private void logHorseInfoBlock(HorseInfo horseInfo, int currentHorseNum, int totalHorses) {
        if (horseInfo == null) {
            return;
        }
        HorseProfile profile = horseInfo.getProfile();
        HorsePedigree pedigree = horseInfo.getPedigree();
        List<HorseRaceHistory> raceHistories = horseInfo.getRaceHistories();

        controller.appendLog(SECTION_SEPARATOR);
        controller.appendLog("Horse " + currentHorseNum + " / " + totalHorses);
        controller.appendLog(SECTION_SEPARATOR);

        controller.appendLog("Horse ID");
        controller.appendLog(safeText(profile != null ? profile.getHorseId() : ""));

        controller.appendLog("Horse Name");
        controller.appendLog(safeText(profile != null ? profile.getHorseName() : ""));

        controller.appendLog("Sex");
        controller.appendLog(safeText(profile != null ? profile.getSex() : ""));

        controller.appendLog("Birthday");
        controller.appendLog(profile != null && profile.getBirthday() != null ? profile.getBirthday().toString() : "");

        controller.appendLog("Trainer");
        controller.appendLog(formatIdAndName(profile != null ? profile.getTrainerId() : null, profile != null ? profile.getTrainerName() : null));

        controller.appendLog("Owner");
        controller.appendLog(formatIdAndName(profile != null ? profile.getOwnerId() : null, profile != null ? profile.getOwnerName() : null));

        controller.appendLog("Breeder");
        controller.appendLog(formatIdAndName(profile != null ? profile.getBreederId() : null, profile != null ? profile.getBreederName() : null));

        // Race History Section
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Race History");
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Date | Race | Finish | Jockey | Distance | Track | Time");
        if (raceHistories != null && !raceHistories.isEmpty()) {
            for (HorseRaceHistory history : raceHistories) {
                if (history != null) {
                    String dateStr = history.getDate() != null ? history.getDate().toString() : "";
                    controller.appendLog(String.format("%s | %s | %s | %s | %s | %s | %s",
                            dateStr,
                            safeText(history.getRaceName()),
                            safeText(history.getFinish()),
                            safeText(history.getJockeyName()),
                            safeText(history.getDistance()),
                            safeText(history.getTrackCondition()),
                            safeText(history.getTime())
                    ));
                }
            }
        }

        // Pedigree Section
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Pedigree");
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Sire | Dam | GrandSire | GrandDam");
        if (pedigree != null) {
            controller.appendLog(String.format("%s | %s | %s | %s",
                    safeText(pedigree.getSire()),
                    safeText(pedigree.getDam()),
                    safeText(pedigree.getGrandsire()),
                    safeText(pedigree.getGranddam())
            ));
        }

        controller.appendLog(SECTION_SEPARATOR);
        controller.appendLog("Horse Finished");
        controller.appendLog(SECTION_SEPARATOR);
    }

    private void logTrainerInfoBlock(TrainerInfo trainerInfo, int currentTrainerNum, int totalTrainers) {
        if (trainerInfo == null) {
            return;
        }
        TrainerProfile profile = trainerInfo.getProfile();
        List<TrainerRaceHistory> raceHistories = trainerInfo.getRaceHistories();

        controller.appendLog(SECTION_SEPARATOR);
        controller.appendLog("Trainer " + currentTrainerNum + " / " + totalTrainers);
        controller.appendLog(SECTION_SEPARATOR);

        controller.appendLog("Trainer ID");
        controller.appendLog(safeText(profile != null ? profile.getTrainerId() : ""));

        controller.appendLog("Kanji Name");
        controller.appendLog(safeText(profile != null ? profile.getKanjiName() : ""));

        controller.appendLog("Katakana Name");
        controller.appendLog(safeText(profile != null ? profile.getKatakanaName() : ""));

        controller.appendLog("Birthday");
        controller.appendLog(profile != null && profile.getBirthday() != null ? profile.getBirthday().toString() : "");

        controller.appendLog("Region");
        controller.appendLog(safeText(profile != null ? profile.getRegion() : ""));

        controller.appendLog("Birthplace");
        controller.appendLog(safeText(profile != null ? profile.getBirthplace() : ""));

        controller.appendLog("Career Wins");
        controller.appendLog(profile != null && profile.getCareerWins() != null ? String.valueOf(profile.getCareerWins()) : "");

        controller.appendLog("This Year Wins");
        controller.appendLog(profile != null && profile.getThisYearWins() != null ? String.valueOf(profile.getThisYearWins()) : "");

        controller.appendLog("Career Earnings");
        controller.appendLog(profile != null && profile.getCareerEarnings() != null ? profile.getCareerEarnings().toPlainString() : "");

        controller.appendLog("This Year Earnings");
        controller.appendLog(profile != null && profile.getThisYearEarnings() != null ? profile.getThisYearEarnings().toPlainString() : "");

        // Race History Section (Show ONLY first five records)
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Recent Race History");
        controller.appendLog(ITEM_SEPARATOR);
        controller.appendLog("Date | Horse | Finish | Race");
        if (raceHistories != null && !raceHistories.isEmpty()) {
            int limit = Math.min(5, raceHistories.size());
            for (int i = 0; i < limit; i++) {
                TrainerRaceHistory history = raceHistories.get(i);
                if (history != null) {
                    String dateStr = history.getDate() != null ? history.getDate().toString() : "";
                    controller.appendLog(String.format("%s | %s | %s | %s",
                            dateStr,
                            safeText(history.getHorseName()),
                            safeText(history.getFinish()),
                            safeText(history.getRaceName())
                    ));
                }
            }
        }

        controller.appendLog(SECTION_SEPARATOR);
        controller.appendLog("Trainer Finished");
        controller.appendLog(SECTION_SEPARATOR);
    }

    private boolean awaitNextCheckpoint() {
        return gate.awaitIfPausedOrStopped();
    }

    private double progressForRace(int raceIndex, int totalRaces) {
        int safeTotalRaces = Math.max(1, totalRaces);
        double normalized = (double) (raceIndex + 1) / safeTotalRaces;
        return RACE_STAGE_START + (RACE_STAGE_SPAN * normalized);
    }

    private double progressForHorse(int horseIndex, int totalHorses) {
        int safeTotal = Math.max(1, totalHorses);
        double normalized = (double) (horseIndex + 1) / safeTotal;
        return HORSE_STAGE_START + (HORSE_STAGE_SPAN * normalized);
    }

    private double progressForTrainer(int trainerIndex, int totalTrainers) {
        int safeTotal = Math.max(1, totalTrainers);
        double normalized = (double) (trainerIndex + 1) / safeTotal;
        return TRAINER_STAGE_START + (TRAINER_STAGE_SPAN * normalized);
    }

    private String resolveErrorMessage(Throwable throwable) {
        if (throwable == null) {
            return "Unknown error";
        }

        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }

        String message = current.getMessage();
        if (message == null || message.isBlank()) {
            message = throwable.getClass().getSimpleName();
        }
        return message;
    }

    private String formatIdAndName(String id, String name) {
        String safeId = safeText(id);
        String safeName = safeText(name);
        if (!safeId.isEmpty() && !safeName.isEmpty()) {
            return safeId + " " + safeName;
        }
        if (!safeName.isEmpty()) {
            return safeName;
        }
        return safeId;
    }

    private String safeText(String value) {
        return value == null ? "" : value.trim();
    }
}
