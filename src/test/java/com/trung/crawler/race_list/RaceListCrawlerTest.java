package com.trung.crawler.race_list;

import com.trung.crawler.core.HtmlProvider;
import com.trung.exception.RaceListCrawlerException;
import com.trung.model.RaceListInfo;
import com.trung.model.RaceSummaryInfo;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RaceListCrawlerTest {

    @Test
    void crawl_ValidHtmlWithDuplicates_ReturnsDeduplicatedListForTargetVenue() {
        String html = raceListHtml(
                "<dl class='RaceList_DataList' style='display : block'>" +
                        "<dt class='RaceList_DataHeader'>" +
                        "<div class='RaceList_Haraimodoshi'>" +
                        "<a class='LinkMore' href='../racecourse/racecourse_page.html?jyo_cd=30&rf=race_list'>Mombetsu TOP</a>" +
                        "</div>" +
                        "<p class='RaceList_DataTitle RaceList_DataTitleLink'><small>6回</small>門別<small>5日目</small></p>" +
                        "<div class='RaceList_DataDesc'>" +
                        "<span class='Weather'>天気：<span class='Icon_Weather Weather01'></span></span>" +
                        "<span class='Shiba'>芝：−</span>" +
                        "<span class='Da'>ダ：稍</span>" +
                        "</div>" +
                        "</dt>" +
                        "<dd class='RaceList_Data'>" +
                        "<ul>" +
                        raceItem("202630070101", "../race/result.html?race_id=202630070101&rf=race_list",
                                "../race/movie.html?race_id=202630070101&rf=race_list",
                                "1R", "北のハードワーカー...(2歳)", "14:15", "Dart", "ダ1000m") +
                        raceItem("202630070101", "../race/result.html?race_id=202630070101&rf=race_list",
                                "../race/movie.html?race_id=202630070101&rf=race_list",
                                "1R", "北のハードワーカー...(2歳)", "14:15", "Dart", "ダ1000m") +
                        "</ul>" +
                        "</dd>" +
                        "</dl>",
                "<dl class='RaceList_DataList' style='display : none'>" +
                        "<dt class='RaceList_DataHeader'>" +
                        "<div class='RaceList_Haraimodoshi'>" +
                        "<a class='LinkMore' href='../racecourse/racecourse_page.html?jyo_cd=44&rf=race_list'>Ohi TOP</a>" +
                        "</div>" +
                        "<p class='RaceList_DataTitle RaceList_DataTitleLink'><small>5回</small>大井<small>3日目</small></p>" +
                        "<div class='RaceList_DataDesc'>" +
                        "<span class='Weather'>天気：<span class='Icon_Weather Weather02'></span></span>" +
                        "<span class='Shiba'>芝：良</span>" +
                        "<span class='Da'>ダ：稍</span>" +
                        "</div>" +
                        "</dt>" +
                        "<dd class='RaceList_Data'>" +
                        "<ul>" +
                        raceItem("202644070201", "../race/result.html?race_id=202644070201&rf=race_list",
                                "../race/movie.html?race_id=202644070201&rf=race_list",
                                "2R", "3歳七八", "14:35", "Shiba", "芝1600m") +
                        "</ul>" +
                        "</dd>" +
                        "</dl>");

        AtomicReference<String> requestedUrl = new AtomicReference<>();
        HtmlProvider htmlProvider = url -> {
            requestedUrl.set(url);
            return html;
        };

        RaceListCrawler crawler = new RaceListCrawler(htmlProvider, new RaceListParser(), new RaceListMapper());
        RaceListInfo source = new RaceListInfo(
                "https://nar.netkeiba.com/top/race_list.html?kaisai_date=20260701&kaisai_id=2026300701",
                "20260701",
                "2026300701",
                "門別",
                false,
                false
        );

        List<RaceSummaryInfo> result = crawler.crawl(source);

        assertEquals("https://nar.netkeiba.com/top/race_list.html?kaisai_date=20260701&kaisai_id=2026300701", requestedUrl.get());
        assertEquals(1, result.size());
        assertEquals("202630070101", result.get(0).getRaceId());
    }

    @Test
    void crawl_BlankUrl_ThrowsException() {
        RaceListCrawler crawler = new RaceListCrawler(url -> "<html></html>", new RaceListParser(), new RaceListMapper());
        RaceListInfo source = new RaceListInfo("", "20260701", "2026300701", "門別", false, false);

        assertThrows(RaceListCrawlerException.class, () -> crawler.crawl(source));
    }

    private String raceListHtml(String... venueBlocks) {
        StringBuilder builder = new StringBuilder();
        builder.append("<html><body>");
        builder.append("<div class='RaceList_Body RaceList_Top'>");
        builder.append("<div class='RaceList_Box'>");
        for (String venueBlock : venueBlocks) {
            builder.append(venueBlock);
        }
        builder.append("</div>");
        builder.append("</div>");
        builder.append("</body></html>");
        return builder.toString();
    }

    private String raceItem(String raceId, String resultHref, String movieHref, String raceNumber, String raceName,
                            String startTime, String surfaceClass, String distanceText) {
        StringBuilder builder = new StringBuilder();
        builder.append("<li class='RaceList_DataItem'>");
        builder.append("<a href='").append(resultHref).append("' class=''>");
        builder.append("<div class='Race_Num Race_Fixed'><span>");
        builder.append("<span class='MyRace_List_Item' id='myrace_").append(raceId).append("' style='display: none;'></span>");
        builder.append(raceNumber);
        builder.append("</span></div>");
        builder.append("<div class='RaceList_ItemContent'>");
        builder.append("<div class='RaceList_ItemTitle'><span class='ItemTitle'>").append(raceName).append("</span></div>");
        builder.append("<div class='RaceData'>");
        builder.append("<span>").append(startTime).append("</span>");
        builder.append("<span class='").append(surfaceClass).append("'>").append(distanceText).append("</span>");
        builder.append("12頭");
        builder.append("<img id='note_").append(raceId).append("' class='disp_none' src='note.png' alt='' width='13'/>");
        builder.append("<img id='myhorse_").append(raceId).append("' class='disp_none' src='myhorse.png' alt='' width='15'/>");
        builder.append("<img class='Icon_Ipat' src='ipat.png' alt='' width='36'/>");
        builder.append("</div>");
        builder.append("</div>");
        builder.append("</a>");
        builder.append("<a href='").append(movieHref).append("' class='LinkIconRaceMovie' id='movie_").append(raceId).append("'>");
        builder.append("<img src='movie.png'/>");
        builder.append("</a>");
        builder.append("</li>");
        return builder.toString();
    }
}
