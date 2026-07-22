package com.trung.model;

import java.util.Objects;

public class RaceListInfo {
    private final String raceListUrl;
    private final String kaisaiDate;
    private final String kaisaiId;
    private final String racetrackName;
    private final boolean nightRace;
    private final boolean gradedRace;

    public RaceListInfo(String raceListUrl, String kaisaiDate, String kaisaiId, 
                        String racetrackName, 
                        boolean nightRace, boolean gradedRace) {
        this.raceListUrl = raceListUrl;
        this.kaisaiDate = kaisaiDate;
        this.kaisaiId = kaisaiId;
        this.racetrackName = racetrackName;
        this.nightRace = nightRace;
        this.gradedRace = gradedRace;
    }

    public String getRaceListUrl() {
        return raceListUrl;
    }

    public String getKaisaiDate() {
        return kaisaiDate;
    }

    public String getKaisaiId() {
        return kaisaiId;
    }

    public String getRacetrackName() {
        return racetrackName;
    }

    public String getRacetrackCode() {
        if (kaisaiId != null && kaisaiId.length() >= 6) {
            return kaisaiId.substring(4, 6);
        }
        return "";
    }

    public boolean isNightRace() {
        return nightRace;
    }

    public boolean isGradedRace() {
        return gradedRace;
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
                ", kaisaiDate='" + kaisaiDate + '\'' +
                ", kaisaiId='" + kaisaiId + '\'' +
                ", racetrackName='" + racetrackName + '\'' +
                ", racetrackCode='" + getRacetrackCode() + '\'' +
                ", nightRace=" + nightRace +
                ", gradedRace=" + gradedRace +
                '}';
    }
}
