package com.trung.model;

import java.time.LocalDate;
import java.util.Objects;

public class HorseRaceHistory {
    private String raceId;
    private String raceName;
    private LocalDate date;
    private String finish;
    private String jockeyId;
    private String jockeyName;
    private String distance;
    private String trackCondition;
    private String time;

    public HorseRaceHistory() {
    }

    public String getRaceId() {
        return raceId;
    }

    public void setRaceId(String raceId) {
        this.raceId = raceId;
    }

    public String getRaceName() {
        return raceName;
    }

    public void setRaceName(String raceName) {
        this.raceName = raceName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getFinish() {
        return finish;
    }

    public void setFinish(String finish) {
        this.finish = finish;
    }

    public String getJockeyId() {
        return jockeyId;
    }

    public void setJockeyId(String jockeyId) {
        this.jockeyId = jockeyId;
    }

    public String getJockeyName() {
        return jockeyName;
    }

    public void setJockeyName(String jockeyName) {
        this.jockeyName = jockeyName;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getTrackCondition() {
        return trackCondition;
    }

    public void setTrackCondition(String trackCondition) {
        this.trackCondition = trackCondition;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HorseRaceHistory that = (HorseRaceHistory) o;
        return Objects.equals(raceId, that.raceId) && Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(raceId, date);
    }

    @Override
    public String toString() {
        return "HorseRaceHistory{" +
                "raceId='" + raceId + '\'' +
                ", raceName='" + raceName + '\'' +
                ", date=" + date +
                ", finish='" + finish + '\'' +
                ", jockeyId='" + jockeyId + '\'' +
                ", jockeyName='" + jockeyName + '\'' +
                '}';
    }
}
