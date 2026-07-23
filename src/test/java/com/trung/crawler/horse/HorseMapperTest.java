package com.trung.crawler.horse;

import com.trung.model.HorseInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class HorseMapperTest {

    private HorseMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new HorseMapper();
    }

    @Test
    void map_NullNode_ReturnsNull() {
        assertNull(mapper.map(null));
    }

    @Test
    void map_SexAgeCoatColor_MapsSexCorrectly() {
        HorseNode nodeMale = new HorseNode();
        nodeMale.getProfileNode().setRawSexAgeColor("牡2歳　鹿毛");
        HorseInfo infoMale = mapper.map(nodeMale);
        assertEquals("MALE", infoMale.getProfile().getSex());
        assertEquals("2歳", infoMale.getProfile().getAge());
        assertEquals("鹿毛", infoMale.getProfile().getCoatColor());

        HorseNode nodeFemale = new HorseNode();
        nodeFemale.getProfileNode().setRawSexAgeColor("牝3歳 栗毛");
        HorseInfo infoFemale = mapper.map(nodeFemale);
        assertEquals("FEMALE", infoFemale.getProfile().getSex());
        assertEquals("3歳", infoFemale.getProfile().getAge());
        assertEquals("栗毛", infoFemale.getProfile().getCoatColor());

        HorseNode nodeGelding = new HorseNode();
        nodeGelding.getProfileNode().setRawSexAgeColor("セ5歳 黒鹿毛");
        HorseInfo infoGelding = mapper.map(nodeGelding);
        assertEquals("GELDING", infoGelding.getProfile().getSex());
        assertEquals("5歳", infoGelding.getProfile().getAge());
        assertEquals("黒鹿毛", infoGelding.getProfile().getCoatColor());
    }

    @Test
    void map_SexAgeCoatColor_WithLeadingSpacesAndStatus_MapsCorrectly() {
        // "　牡4歳　黒鹿毛" -> MALE, 4歳, 黒鹿毛
        HorseNode node1 = new HorseNode();
        node1.getProfileNode().setRawSexAgeColor("　牡4歳　黒鹿毛");
        HorseInfo info1 = mapper.map(node1);
        assertEquals("MALE", info1.getProfile().getSex());
        assertEquals("4歳", info1.getProfile().getAge());
        assertEquals("黒鹿毛", info1.getProfile().getCoatColor());

        // "　牝6歳　栗毛" -> FEMALE, 6歳, 栗毛
        HorseNode node2 = new HorseNode();
        node2.getProfileNode().setRawSexAgeColor("　牝6歳　栗毛");
        HorseInfo info2 = mapper.map(node2);
        assertEquals("FEMALE", info2.getProfile().getSex());
        assertEquals("6歳", info2.getProfile().getAge());
        assertEquals("栗毛", info2.getProfile().getCoatColor());

        // "抹消　牝2歳　鹿毛" -> FEMALE, 2歳, 鹿毛
        HorseNode node3 = new HorseNode();
        node3.getProfileNode().setRawSexAgeColor("抹消　牝2歳　鹿毛");
        HorseInfo info3 = mapper.map(node3);
        assertEquals("FEMALE", info3.getProfile().getSex());
        assertEquals("2歳", info3.getProfile().getAge());
        assertEquals("鹿毛", info3.getProfile().getCoatColor());

        // "　セン5歳　青毛" -> GELDING, 5歳, 青毛
        HorseNode node4 = new HorseNode();
        node4.getProfileNode().setRawSexAgeColor("　セン5歳　青毛");
        HorseInfo info4 = mapper.map(node4);
        assertEquals("GELDING", info4.getProfile().getSex());
        assertEquals("5歳", info4.getProfile().getAge());
        assertEquals("青毛", info4.getProfile().getCoatColor());

        // "　セ7歳　芦毛" -> GELDING, 7歳, 芦毛
        HorseNode node5 = new HorseNode();
        node5.getProfileNode().setRawSexAgeColor("　セ7歳　芦毛");
        HorseInfo info5 = mapper.map(node5);
        assertEquals("GELDING", info5.getProfile().getSex());
        assertEquals("7歳", info5.getProfile().getAge());
        assertEquals("芦毛", info5.getProfile().getCoatColor());
    }

    @Test
    void map_Birthday_MapsToLocalDate() {
        LocalDate date = mapper.parseDate("2024年2月17日");
        assertNotNull(date);
        assertEquals(LocalDate.of(2024, 2, 17), date);

        assertNull(mapper.parseDate(null));
        assertNull(mapper.parseDate(""));
        assertNull(mapper.parseDate("不明"));
    }

    @Test
    void map_Money_MapsToBigDecimalInYen() {
        BigDecimal money120Man = mapper.parseMoney("120万円");
        assertNotNull(money120Man);
        assertEquals(new BigDecimal("1200000"), money120Man);

        BigDecimal money0Man = mapper.parseMoney("0万円");
        assertNotNull(money0Man);
        assertEquals(BigDecimal.ZERO, money0Man);

        BigDecimal money440ManWithAuctionInfo = mapper.parseMoney("440万円 (2025年 北海道サマーセール)");
        assertNotNull(money440ManWithAuctionInfo);
        assertEquals(new BigDecimal("4400000"), money440ManWithAuctionInfo);

        assertNull(mapper.parseMoney(null));
        assertNull(mapper.parseMoney("-"));
    }

    @Test
    void map_IdExtractionFromHrefs_ExtractsCorrectIds() {
        assertEquals("05723", mapper.extractId("/trainer/05723/", Pattern.compile("/trainer/(\\d+)/?")));
        assertEquals("099031", mapper.extractId("/owner/099031/", Pattern.compile("/owner/(\\d+)/?")));
        assertEquals("560208", mapper.extractId("/breeder/560208/", Pattern.compile("/breeder/(\\d+)/?")));
        assertEquals("2024103830", mapper.extractId("/horse/2024103830/", Pattern.compile("/horse/(\\d+)/?")));
        assertEquals("202630070101", mapper.extractId("/race/202630070101/", Pattern.compile("/race/(\\d{12})/?")));
        assertEquals("a05df", mapper.extractId("/jockey/result/recent/a05df/", Pattern.compile("/jockey/(?:result/recent/)?([a-zA-Z0-9]+)/?")));
    }

    @Test
    void map_Pedigree_MapsAllAncestors() {
        HorseNode node = new HorseNode();
        HorsePedigreeNode pNode = node.getPedigreeNode();
        pNode.setSire("サンダースノー");
        pNode.setDam("カウントオンミー");
        pNode.setGrandsire("Helmet");
        pNode.setGranddam("Eastern Joy");
        pNode.setMaternalGrandsire("バブルガムフェロー");
        pNode.setMaternalGranddam("サンセットバレー");

        HorseInfo info = mapper.map(node);
        assertNotNull(info.getPedigree());
        assertEquals("サンダースノー", info.getPedigree().getSire());
        assertEquals("カウントオンミー", info.getPedigree().getDam());
        assertEquals("Helmet", info.getPedigree().getGrandsire());
        assertEquals("Eastern Joy", info.getPedigree().getGranddam());
        assertEquals("バブルガムフェロー", info.getPedigree().getMaternalGrandsire());
        assertEquals("サンセットバレー", info.getPedigree().getMaternalGranddam());
    }

    @Test
    void map_RaceHistory_MapsHistoryList() {
        HorseNode node = new HorseNode();
        HorseRaceHistoryNode hNode = new HorseRaceHistoryNode();
        hNode.setRawDate("2026/07/21");
        hNode.setRawRaceName("2歳未勝利");
        hNode.setRawRaceHref("/race/202630072105/");
        hNode.setRawFinish("2");
        hNode.setRawJockeyName("阿部龍");
        hNode.setRawJockeyHref("/jockey/result/recent/a05df/");
        hNode.setRawDistance("ダ1000");
        hNode.setRawTrackCondition("良");
        hNode.setRawTime("1:01.9");

        node.setRaceHistoryNodes(List.of(hNode));

        HorseInfo info = mapper.map(node);
        assertNotNull(info.getRaceHistories());
        assertEquals(1, info.getRaceHistories().size());

        var history = info.getRaceHistories().get(0);
        assertEquals("202630072105", history.getRaceId());
        assertEquals("2歳未勝利", history.getRaceName());
        assertEquals(LocalDate.of(2026, 7, 21), history.getDate());
        assertEquals("2", history.getFinish());
        assertEquals("a05df", history.getJockeyId());
        assertEquals("阿部龍", history.getJockeyName());
        assertEquals("ダ1000", history.getDistance());
        assertEquals("良", history.getTrackCondition());
        assertEquals("1:01.9", history.getTime());
    }
}
