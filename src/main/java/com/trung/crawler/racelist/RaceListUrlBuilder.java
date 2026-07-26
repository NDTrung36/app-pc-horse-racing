package com.trung.crawler.racelist;

import com.trung.exception.ParseException;

public final class RaceListUrlBuilder {
    private static final String BASE_URL = "https://nar.netkeiba.com/top/race_list.html";

    public String buildUrl(String kaisaiId) {
        if (kaisaiId == null || kaisaiId.isBlank()) {
            throw new ParseException("Invalid kaisai_id parameter: kaisai_id must not be blank.");
        }
        return BASE_URL + "?kaisai_id=" + kaisaiId;
    }
}
