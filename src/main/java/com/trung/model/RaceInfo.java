package com.trung.model;

import java.util.Objects;

public final class RaceInfo {
    private final String raceUrl;
    private final String raceId;
    private final String raceName;

    public RaceInfo(String raceUrl, String raceId, String raceName) {
        this.raceUrl = raceUrl;
        this.raceId = raceId;
        this.raceName = raceName;
    }

    public RaceInfo(String raceUrl, String raceId) {
        this(raceUrl, raceId, "");
    }

    public String getRaceUrl() {
        return raceUrl;
    }

    public String getRaceId() {
        return raceId;
    }

    public String getRaceName() {
        return raceName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RaceInfo raceInfo = (RaceInfo) o;
        return Objects.equals(raceId, raceInfo.raceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(raceId);
    }

    @Override
    public String toString() {
        return "RaceInfo{" +
                "raceUrl='" + raceUrl + '\'' +
                ", raceId='" + raceId + '\'' +
                ", raceName='" + raceName + '\'' +
                '}';
    }
}
