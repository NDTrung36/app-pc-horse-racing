package com.trung.crawler.trainer;

import com.trung.crawler.core.BaseCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.TrainerCrawlerException;
import com.trung.model.TrainerInfo;
import com.trung.selenium.BrowserManager;
import com.trung.selenium.TrainerHtmlProvider;
import com.trung.selenium.WaitUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TrainerCrawler extends BaseCrawler<TrainerNode, TrainerInfo> {
    private static final Logger logger = LoggerFactory.getLogger(TrainerCrawler.class);

    private static final Pattern TRAINER_ID_EXTRACTOR = Pattern.compile("(?:/trainer/|id=)(\\d+)");
    private static final String PROFILE_URL_FORMAT = "https://db.netkeiba.com/trainer/%s/";
    private static final String HISTORY_URL_FORMAT = "https://db.netkeiba.com/trainer/race.html?id=%s";

    private final TrainerParser trainerParser;
    private final TrainerMapper trainerMapper;

    public TrainerCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil, TrainerParser parser) {
        this(driver, browserManager, waitUtil, parser, new TrainerMapper());
    }

    public TrainerCrawler(WebDriver driver, BrowserManager browserManager, WaitUtil waitUtil,
                          TrainerParser parser, TrainerMapper mapper) {
        super(new TrainerHtmlProvider(driver, browserManager, waitUtil), parser, mapper);
        this.trainerParser = parser;
        this.trainerMapper = mapper;
    }

    public TrainerCrawler(HtmlProvider htmlProvider, TrainerParser parser, TrainerMapper mapper) {
        super(htmlProvider, parser, mapper);
        this.trainerParser = parser;
        this.trainerMapper = mapper;
    }

    public TrainerInfo crawlTrainer(String trainerIdOrUrl) {
        if (trainerIdOrUrl == null || trainerIdOrUrl.isBlank()) {
            throw new TrainerCrawlerException("Trainer ID or URL cannot be null or blank.");
        }

        String trainerId = extractTrainerId(trainerIdOrUrl);
        if (trainerId == null || trainerId.isBlank()) {
            throw new TrainerCrawlerException("Could not extract valid trainer ID from: " + trainerIdOrUrl);
        }

        String profileUrl = String.format(PROFILE_URL_FORMAT, trainerId);
        String historyUrl = String.format(HISTORY_URL_FORMAT, trainerId);

        logger.info("Starting trainer crawl for ID: {}", trainerId);

        TrainerNode trainerNode = new TrainerNode();
        trainerNode.getProfileNode().setRawTrainerId(trainerId);

        // Step 1: Profile page
        try {
            logger.info("Opening trainer profile: {}", profileUrl);
            String profileHtml = htmlProvider.getHtml(profileUrl);

            logger.info("Parsing profile...");
            Document profileDoc = Jsoup.parse(profileHtml);
            TrainerProfileNode profileNode = trainerParser.parseProfile(profileDoc);
            profileNode.setRawTrainerId(trainerId);
            trainerNode.setProfileNode(profileNode);
        } catch (Exception e) {
            if (e instanceof TrainerCrawlerException) {
                throw (TrainerCrawlerException) e;
            }
            throw new TrainerCrawlerException("Failed to crawl Trainer profile for ID: " + trainerId, e);
        }

        // Step 2: History page (Optional)
        try {
            logger.info("Opening history page: {}", historyUrl);
            String historyHtml = htmlProvider.getHtml(historyUrl);

            logger.info("Parsing history...");
            Document historyDoc = Jsoup.parse(historyHtml);
            List<TrainerRaceHistoryNode> historyNodes = trainerParser.parseHistory(historyDoc);
            trainerNode.setRaceHistoryNodes(historyNodes);
        } catch (Exception e) {
            logger.warn("Could not parse trainer race history for ID: {}. Reason: {}", trainerId, e.getMessage());
        }

        // Step 3: Map to TrainerInfo domain model
        logger.info("Mapping TrainerInfo...");
        TrainerInfo info = trainerMapper.map(trainerNode);

        if (info == null || info.getProfile() == null) {
            throw new TrainerCrawlerException("Failed to map TrainerInfo for ID: " + trainerId);
        }

        logger.info("Completed trainer crawl for ID: {}", trainerId);
        return info;
    }

    @Override
    public List<TrainerInfo> crawl(String url) {
        TrainerInfo info = crawlTrainer(url);
        return List.of(info);
    }

    private String extractTrainerId(String input) {
        if (input == null) return null;
        String trimmed = input.trim();

        if (trimmed.matches("\\d+")) {
            return trimmed;
        }

        Matcher matcher = TRAINER_ID_EXTRACTOR.matcher(trimmed);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
