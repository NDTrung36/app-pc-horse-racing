package com.trung.crawler.trainer;

import com.trung.model.TrainerInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrainerMapperTest {

    private TrainerMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TrainerMapper();
    }

    @Test
    void map_NullNode_ReturnsNull() {
        assertNull(mapper.map(null));
    }

    @Test
    void map_ProfileNode_MapsAllTypesCorrectly() {
        TrainerNode node = new TrainerNode();
        TrainerProfileNode pNode = node.getProfileNode();
        pNode.setRawTrainerId("05723");
        pNode.setRawKanjiName("川島雅人");
        pNode.setRawKatakanaName("カワシママサト");
        pNode.setRawBirthday("1973/02/25");
        pNode.setRawRegion("地方");
        pNode.setRawBirthplace("茨城県");
        pNode.setRawDebutYear("2001年");
        pNode.setRawCareerWins("123勝");
        pNode.setRawThisYearWins("5勝");
        pNode.setRawCareerEarnings("1000万円");
        pNode.setRawFirstWinRaceHref("/race/2001010101/");
        pNode.setRawFirstWinHorseHref("/horse/2000100001/");

        TrainerInfo info = mapper.map(node);

        assertNotNull(info);
        assertNotNull(info.getProfile());
        assertEquals("05723", info.getProfile().getTrainerId());
        assertEquals("川島雅人", info.getProfile().getKanjiName());
        assertEquals("カワシママサト", info.getProfile().getKatakanaName());
        assertEquals(LocalDate.of(1973, 2, 25), info.getProfile().getBirthday());
        assertEquals("地方", info.getProfile().getRegion());
        assertEquals("茨城県", info.getProfile().getBirthplace());
        assertEquals(2001, info.getProfile().getDebutYear());
        assertEquals(123, info.getProfile().getCareerWins());
        assertEquals(5, info.getProfile().getThisYearWins());
        assertEquals(new BigDecimal("10000000"), info.getProfile().getCareerEarnings());
        assertEquals("2001010101", info.getProfile().getFirstWinRaceId());
        assertEquals("2000100001", info.getProfile().getFirstWinHorseId());
    }

    @Test
    void map_RaceHistoryNodes_MapsTypedHistoryList() {
        TrainerNode node = new TrainerNode();
        TrainerRaceHistoryNode hNode = new TrainerRaceHistoryNode();
        hNode.setRawDate("2026/07/21");
        hNode.setRawVenue("盛岡3");
        hNode.setRawRaceName("2歳未勝利");
        hNode.setRawRaceHref("/race/202630072105/");
        hNode.setRawRunnerCount("10");
        hNode.setRawGateNumber("4");
        hNode.setRawHorseNumber("8");
        hNode.setRawFinish("2");
        hNode.setRawHorseName("リュウノアキレス");
        hNode.setRawHorseHref("/horse/2024103830/");
        hNode.setRawJockeyName("阿部龍");
        hNode.setRawJockeyHref("/jockey/result/recent/a05df/");
        hNode.setRawWeightCarried("55");
        hNode.setRawDistance("ダ1000");
        hNode.setRawTrackCondition("良");
        hNode.setRawTime("1:01.9");
        hNode.setRawWinnerName("ヴィーナスフロスト");
        hNode.setRawWinnerHref("/horse/2024100002/");

        node.setRaceHistoryNodes(List.of(hNode));

        TrainerInfo info = mapper.map(node);

        assertNotNull(info.getRaceHistories());
        assertEquals(1, info.getRaceHistories().size());

        var h = info.getRaceHistories().get(0);
        assertEquals(LocalDate.of(2026, 7, 21), h.getDate());
        assertEquals("盛岡3", h.getVenue());
        assertEquals("2歳未勝利", h.getRaceName());
        assertEquals("202630072105", h.getRaceId());
        assertEquals(10, h.getRunnerCount());
        assertEquals(4, h.getGateNumber());
        assertEquals(8, h.getHorseNumber());
        assertEquals("2", h.getFinish());
        assertEquals("リュウノアキレス", h.getHorseName());
        assertEquals("2024103830", h.getHorseId());
        assertEquals("阿部龍", h.getJockeyName());
        assertEquals("a05df", h.getJockeyId());
        assertEquals(new BigDecimal("55"), h.getWeightCarried());
        assertEquals("ダ1000", h.getDistance());
        assertEquals("良", h.getTrackCondition());
        assertEquals("1:01.9", h.getTime());
        assertEquals("2024100002", h.getWinnerId());
    }

    @Test
    void parseDate_VariousFormats_ParsesSuccessfully() {
        assertEquals(LocalDate.of(1973, 2, 25), mapper.parseDate("1973/02/25"));
        assertEquals(LocalDate.of(2001, 1, 1), mapper.parseDate("2001年01月01日"));
        assertNull(mapper.parseDate(null));
        assertNull(mapper.parseDate("invalid"));
    }

    @Test
    void parseWins_VariousFormats_ParsesSuccessfully() {
        assertEquals(5, mapper.parseWins("JRA 0勝(0勝) 地方 5勝(341勝)"));
        assertEquals(5, mapper.parseWins("JRA 0勝（0勝） 地方 5勝（341勝）"));
        assertEquals(193, mapper.parseWins("JRA 0勝 地方 193勝"));
        assertNull(mapper.parseWins(null));
    }

    @Test
    void parseMoney_VariousFormats_ParsesSuccessfully() {
        assertEquals(new BigDecimal("4400000"), mapper.parseMoney("440万円"));
        assertEquals(BigDecimal.ZERO, mapper.parseMoney("0"));
        assertNull(mapper.parseMoney(null));
    }
}
