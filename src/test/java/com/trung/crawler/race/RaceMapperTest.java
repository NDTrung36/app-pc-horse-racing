package com.trung.crawler.race;

import com.trung.model.RaceInfo;
import com.trung.model.RaceResultRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RaceMapperTest {

    private RaceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new RaceMapper();
    }

    @Test
    void map_NullNode_ReturnsNull() {
        assertNull(mapper.map(null));
    }

    @Test
    void mapSurface_CorrectlyMapsSurfaceAndDistance() {
        RaceNode node = new RaceNode();
        node.setRawDistanceSurface("ダ1000m");

        RaceInfo info = mapper.map(node);
        assertEquals("DIRT", info.getSurface());
        assertEquals(1000, info.getDistance());

        node.setRawDistanceSurface("芝1600m");
        info = mapper.map(node);
        assertEquals("TURF", info.getSurface());
        assertEquals(1600, info.getDistance());

        node.setRawDistanceSurface("障3000m");
        info = mapper.map(node);
        assertEquals("JUMP", info.getSurface());
        assertEquals(3000, info.getDistance());
    }

    @Test
    void mapWeather_TextPrimaryAndIconFallback() {
        RaceNode node = new RaceNode();
        node.setRawWeatherText("晴");
        node.setRawWeatherIconClass("Icon_Weather Weather02");

        RaceInfo info = mapper.map(node);
        assertEquals("SUNNY", info.getWeather());

        node.setRawWeatherText("");
        info = mapper.map(node);
        assertEquals("CLOUDY", info.getWeather());

        node.setRawWeatherIconClass("Icon_Weather Weather03");
        info = mapper.map(node);
        assertEquals("RAINY", info.getWeather());

        node.setRawWeatherIconClass("Icon_Weather Weather04");
        info = mapper.map(node);
        assertEquals("LIGHT_RAIN", info.getWeather());

        node.setRawWeatherIconClass("Icon_Weather Weather05");
        info = mapper.map(node);
        assertEquals("SNOWY", info.getWeather());
    }

    @Test
    void mapTrackCondition_MapsGoodHeavyBadSlightlyHeavy() {
        RaceNode node = new RaceNode();

        node.setRawTrackCondition("馬場:良");
        assertEquals("GOOD", mapper.map(node).getTrackCondition());

        node.setRawTrackCondition("馬場:稍重");
        assertEquals("SLIGHTLY_HEAVY", mapper.map(node).getTrackCondition());

        node.setRawTrackCondition("馬場:重");
        assertEquals("HEAVY", mapper.map(node).getTrackCondition());

        node.setRawTrackCondition("馬場:不良");
        assertEquals("BAD", mapper.map(node).getTrackCondition());
    }

    @Test
    void mapDirection_MapsRightLeftStraight() {
        RaceNode node = new RaceNode();

        node.setRawDirection("右");
        assertEquals("RIGHT", mapper.map(node).getTrackDirection());

        node.setRawDirection("左");
        assertEquals("LEFT", mapper.map(node).getTrackDirection());

        node.setRawDirection("直");
        assertEquals("STRAIGHT", mapper.map(node).getTrackDirection());
    }

    @Test
    void mapPrize_ParsesPrizeList() {
        RaceNode node = new RaceNode();
        node.setRawPrize("本賞金:50.0、14.0、10.5、7.0、3.5万円");

        RaceInfo info = mapper.map(node);
        List<BigDecimal> prizes = info.getPrizeList();
        assertEquals(5, prizes.size());
        assertEquals(new BigDecimal("50.0"), prizes.get(0));
        assertEquals(new BigDecimal("14.0"), prizes.get(1));
        assertEquals(new BigDecimal("10.5"), prizes.get(2));
        assertEquals(new BigDecimal("7.0"), prizes.get(3));
        assertEquals(new BigDecimal("3.5"), prizes.get(4));
    }

    @Test
    void mapHorseWeight_ParsesWeightAndChange() {
        RaceNode node = new RaceNode();
        RaceResultRowNode rowNode = new RaceResultRowNode();
        rowNode.setRawHorseWeight("496(+2)");
        node.setRawResultRows(List.of(rowNode));

        RaceInfo info = mapper.map(node);
        RaceResultRow row = info.getResultRows().get(0);
        assertEquals("496", row.getHorseWeight());
        assertEquals("+2", row.getHorseWeightChange());
    }

    @Test
    void mapStatus_MapsCompletedCancelledAbandoned() {
        RaceNode node = new RaceNode();
        assertEquals("COMPLETED", mapper.map(node).getStatus());

        node.setRawStatus("レース中止");
        assertEquals("ABANDONED", mapper.map(node).getStatus());

        RaceNode cancelledNode = new RaceNode();
        RaceResultRowNode rowNode = new RaceResultRowNode();
        rowNode.setRawFinishPosition("取");
        cancelledNode.setRawResultRows(List.of(rowNode));
        assertEquals("CANCELLED", mapper.map(cancelledNode).getStatus());
    }
}
