package com.trung.task;

import com.trung.controller.MainController;
import com.trung.crawler.race_list.RaceListCrawler;
import com.trung.crawler.race_list.RaceListMapper;
import com.trung.crawler.race_list.RaceListParser;
import com.trung.model.RaceListInfo;
import com.trung.model.RaceSummaryInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.WaitUtil;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class RaceListCrawlTask {
    private static final Logger logger = LoggerFactory.getLogger(RaceListCrawlTask.class);
    private static final String SECTION_SEPARATOR = "========================================";
    private static final String ITEM_SEPARATOR = "----------------------------------------";
    private static final double RACE_STAGE_START = 0.20;
    private static final double RACE_STAGE_SPAN = 0.75;

    private final MainController controller;
    private final RaceListCrawler raceListCrawler;
    private final CrawlExecutionGate gate;

    public RaceListCrawlTask(MainController controller, WebDriver driver, BrowserManager browserManager,
                             WaitUtil waitUtil, CrawlExecutionGate gate) {
        this.controller = controller;
        this.raceListCrawler = new RaceListCrawler(driver, browserManager, waitUtil, new RaceListParser(), new RaceListMapper());
        this.gate = gate;
    }

    public void crawl(List<RaceListInfo> raceListInfos) {
        if (raceListInfos == null || raceListInfos.isEmpty()) {
            logger.info("No race list entries to crawl.");
            return;
        }

        int totalVenues = raceListInfos.size();
        for (int venueIndex = 0; venueIndex < totalVenues; venueIndex++) {
            if (!awaitNextCheckpoint()) {
                return;
            }

            RaceListInfo raceListInfo = raceListInfos.get(venueIndex);
            if (raceListInfo == null) {
                logger.warn("Skipping null RaceListInfo at index {}", venueIndex);
                continue;
            }

            crawlVenue(raceListInfo, venueIndex, totalVenues);
            if (gate.isStopRequested()) {
                return;
            }
        }
    }

    private void crawlVenue(RaceListInfo raceListInfo, int venueIndex, int totalVenues) {
        String venueName = safeText(raceListInfo.getRacetrackName());

        controller.updateStatus("Opening Race List");
        controller.appendLog(SECTION_SEPARATOR);
        controller.appendLog("Race List");
        controller.appendLog(venueName);
        controller.appendLog(SECTION_SEPARATOR);
        controller.updateProgress(progressForVenue(venueIndex, totalVenues, 0.0));

        if (!awaitNextCheckpoint()) {
            return;
        }

        try {
            controller.updateStatus("Parsing Race List");
            controller.updateProgress(progressForVenue(venueIndex, totalVenues, 0.25));

            List<RaceSummaryInfo> summaries = raceListCrawler.crawl(raceListInfo);
            if (!awaitNextCheckpoint()) {
                return;
            }

            controller.updateStatus("Found " + summaries.size() + " Race");
            controller.appendLog("Found " + summaries.size() + " Race");
            controller.appendLog(ITEM_SEPARATOR);
            controller.updateProgress(progressForVenue(venueIndex, totalVenues, 0.50));

            if (!summaries.isEmpty()) {
                for (int summaryIndex = 0; summaryIndex < summaries.size(); summaryIndex++) {
                    if (!awaitNextCheckpoint()) {
                        return;
                    }

                    RaceSummaryInfo summary = summaries.get(summaryIndex);
                    logSummary(summary, summaryIndex < summaries.size() - 1);
                    controller.updateProgress(progressForVenue(
                            venueIndex,
                            totalVenues,
                            0.50 + (0.50 * (summaryIndex + 1) / summaries.size())
                    ));
                }
            }
        } catch (Exception e) {
            if (gate.isStopRequested()) {
                return;
            }

            String reason = resolveErrorMessage(e);
            logger.warn("Skipping Race List [{}] due to error: {}", venueName, reason, e);
            controller.updateStatus("Skipping Race List");
            controller.appendLog("WARN");
            controller.appendLog("Skipping Race List");
            controller.appendLog(venueName);
            controller.appendLog("Reason:");
            controller.appendLog(reason);
            controller.appendLog("");
        } finally {
            if (!gate.isStopRequested()) {
                controller.updateProgress(progressForVenue(venueIndex, totalVenues, 1.0));
            }
        }
    }

    private void logSummary(RaceSummaryInfo summary, boolean appendSeparator) {
        if (summary == null) {
            return;
        }

        String raceNumber = safeText(summary.getRaceNumber());
        String raceName = safeText(summary.getRaceName());
        String raceUrl = safeText(summary.getRaceUrl());

        logger.info("Race summary: {} | {} | {}", raceNumber, raceName, raceUrl);
        controller.appendLog(raceNumber);
        controller.appendLog(raceName);
        controller.appendLog(raceUrl);

        if (appendSeparator) {
            controller.appendLog(ITEM_SEPARATOR);
        }
    }

    private boolean awaitNextCheckpoint() {
        return gate.awaitIfPausedOrStopped();
    }

    private double progressForVenue(int venueIndex, int totalVenues, double venueRatio) {
        int safeTotalVenues = Math.max(1, totalVenues);
        double normalized = (venueIndex + venueRatio) / safeTotalVenues;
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
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
