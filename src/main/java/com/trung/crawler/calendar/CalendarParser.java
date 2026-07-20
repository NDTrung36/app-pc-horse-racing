package com.trung.crawler.calendar;

import com.trung.exception.CalendarCrawlerException;
import com.trung.model.RaceListInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CalendarParser {
    private static final String CALENDAR_TABLE_SELECTOR = "table.Calendar_Table";
    private static final String RACE_LINK_SELECTOR = "table.Calendar_Table td.HaveData a[href*='race_list.html']";
    private static final String BASE_URL = "https://nar.netkeiba.com";

    public List<RaceListInfo> parse(WebDriver driver) {
        try {
            driver.findElement(By.cssSelector(CALENDAR_TABLE_SELECTOR));
        } catch (Exception e) {
            throw new CalendarCrawlerException("Calendar table (" + CALENDAR_TABLE_SELECTOR + ") not found. Page might be in maintenance or structure changed.", e);
        }

        List<WebElement> elements = driver.findElements(By.cssSelector(RACE_LINK_SELECTOR));
        if (elements.isEmpty()) {
            return new ArrayList<>();
        }

        Set<RaceListInfo> uniqueRaceList = new LinkedHashSet<>();

        for (WebElement element : elements) {
            try {
                String href = element.getAttribute("href");
                if (href == null || href.isEmpty()) {
                    continue;
                }

                String absoluteUrl = resolveUrl(href);
                String kaisaiDate = getQueryParam(absoluteUrl, "kaisai_date");
                String kaisaiId = getQueryParam(absoluteUrl, "kaisai_id");

                if (kaisaiDate == null || kaisaiId == null) {
                    continue;
                }

                String racetrackName = "";
                try {
                    WebElement jyoNameElement = element.findElement(By.cssSelector("span.JyoName"));
                    racetrackName = jyoNameElement.getText().trim();
                } catch (Exception e) {
                    // Span.JyoName text extraction failed or not found
                }

                String racetrackCode = "";
                if (kaisaiId.length() >= 6) {
                    racetrackCode = kaisaiId.substring(4, 6);
                }

                boolean nightRace = false;
                boolean gradedRace = false;
                try {
                    WebElement parent = element.findElement(By.xpath(".."));
                    String parentText = parent.getText();
                    if (parentText.contains("☆")) {
                        nightRace = true;
                    }
                    if (parentText.contains("Ｇ")) {
                        gradedRace = true;
                    }
                } catch (Exception e) {
                    // Fallback to element text
                    String elementText = element.getText();
                    if (elementText.contains("☆")) {
                        nightRace = true;
                    }
                    if (elementText.contains("Ｇ")) {
                        gradedRace = true;
                    }
                }

                RaceListInfo info = new RaceListInfo(
                        absoluteUrl,
                        kaisaiDate,
                        kaisaiId,
                        racetrackName,
                        racetrackCode,
                        nightRace,
                        gradedRace
                );
                uniqueRaceList.add(info);

            } catch (Exception e) {
                // Continue parsing other elements in case of transient errors
            }
        }

        return new ArrayList<>(uniqueRaceList);
    }

    private String resolveUrl(String url) {
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        if (url.startsWith("../")) {
            return BASE_URL + url.substring(2);
        }
        if (url.startsWith("/")) {
            return BASE_URL + url;
        }
        return BASE_URL + "/" + url;
    }

    private String getQueryParam(String url, String paramName) {
        try {
            URI uri = new URI(url);
            String query = uri.getQuery();
            if (query == null) return null;
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                int idx = pair.indexOf("=");
                if (idx > 0 && pair.substring(0, idx).equals(paramName)) {
                    return pair.substring(idx + 1);
                }
            }
        } catch (URISyntaxException e) {
            // Ignore
        }
        return null;
    }
}
