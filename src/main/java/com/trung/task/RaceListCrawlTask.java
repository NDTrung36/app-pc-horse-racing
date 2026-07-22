package com.trung.task;

import com.trung.controller.MainController;
import com.trung.crawler.race.RaceCrawler;
import com.trung.crawler.race.RaceMapper;
import com.trung.crawler.race.RaceParser;
import com.trung.crawler.race_list.RaceListCrawler;
import com.trung.crawler.race_list.RaceListMapper;
import com.trung.crawler.race_list.RaceListParser;
import com.trung.model.CornerInfo;
import com.trung.model.RaceInfo;
import com.trung.model.RaceListInfo;
import com.trung.model.RaceResultRow;
import com.trung.model.RaceSummaryInfo;
import com.trung.model.RefundInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RaceListCrawlTask {
    private static final Logger logger = LoggerFactory.getLogger(RaceListCrawlTask.class);
    private static final String SECTION_SEPARATOR = "==================================================";
    private static final String ITEM_SEPARATOR = "----------------------------------------";
    private static final double RACE_STAGE_START = 0.20;
    private static final double RACE_STAGE_SPAN = 0.80;

    private final MainController controller;
    private final RaceListCrawler raceListCrawler;
    private final RaceCrawler raceCrawler;
    private final CrawlExecutionGate gate;

    public RaceListCrawlTask(MainController controller, WebDriver driver, BrowserManager browserManager,
                             WaitUtil waitUtil, CrawlExecutionGate gate) {
        this.controller = controller;
        this.raceListCrawler = new RaceListCrawler(driver, browserManager, waitUtil, new RaceListParser(), new RaceListMapper());
        this.raceCrawler = new RaceCrawler(driver, browserManager, waitUtil, new RaceParser(), new RaceMapper());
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

        int totalRaces = allSummaries.size();
        controller.updateStatus("Found " + totalRaces + " Race");
        controller.appendLog("Found " + totalRaces + " Race");

        if (totalRaces == 0) {
            return;
        }

        for (int i = 0; i < totalRaces; i++) {
            if (!awaitNextCheckpoint()) {
                return;
            }

            RaceSummaryInfo summary = allSummaries.get(i);
            crawlSingleRace(summary, i, totalRaces);

            if (gate.isStopRequested()) {
                return;
            }
        }
    }

    private void crawlSingleRace(RaceSummaryInfo summary, int raceIndex, int totalRaces) {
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
                return;
            }

            controller.appendLog("Parsed RaceInfo");
            logRaceInfoBlock(raceInfo, currentRaceNum, totalRaces);
            controller.appendLog("Completed Race");

            logger.info("Successfully crawled race: {}/{} [{}]", currentRaceNum, totalRaces, raceInfo.getRaceId());
        } catch (Exception e) {
            if (gate.isStopRequested()) {
                return;
            }
            String reason = resolveErrorMessage(e);
            logger.warn("Skipping Race [{}] due to error: {}", raceName, reason, e);
            controller.appendLog("WARN");
            controller.appendLog("Skipping Race");
            controller.appendLog(raceName);
            controller.appendLog("Reason:");
            controller.appendLog(reason);
        } finally {
            if (!gate.isStopRequested()) {
                double progress = progressForRace(raceIndex, totalRaces);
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

    private boolean awaitNextCheckpoint() {
        return gate.awaitIfPausedOrStopped();
    }

    private double progressForRace(int raceIndex, int totalRaces) {
        int safeTotalRaces = Math.max(1, totalRaces);
        double normalized = (double) (raceIndex + 1) / safeTotalRaces;
        return RACE_STAGE_START + (RACE_STAGE_SPAN * normalized);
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

    private String safeText(String value) {
        return value == null ? "" : value.trim();
    }
}
