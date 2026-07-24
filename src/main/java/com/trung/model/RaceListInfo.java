package com.trung.model;

import java.util.Objects;

public final class RaceListInfo {
    private final String raceListUrl;
    private final String kaisaiId;

    public RaceListInfo(String raceListUrl, String kaisaiId, String racetrackName) {
        this.raceListUrl = raceListUrl;
        this.kaisaiId = kaisaiId;
    }

    public String getRaceListUrl() {
        return raceListUrl;
    }

    public String getKaisaiId() {
        return kaisaiId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RaceListInfo that = (RaceListInfo) o;
        return Objects.equals(raceListUrl, that.raceListUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(raceListUrl);
    }

    @Override
    public String toString() {
        return "RaceListInfo{" +
                "raceListUrl='" + raceListUrl + '\'' +
                ", kaisaiId='" + kaisaiId + '\'' +
                '}';
    }
}
