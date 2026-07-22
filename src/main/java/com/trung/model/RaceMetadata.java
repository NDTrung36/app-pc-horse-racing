package com.trung.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RaceMetadata {
    private String raceId;
    private String kaisaiId;
    private String raceNumber;
    private String raceName;
    private String venueName;
    private Integer distance;
    private String surface;
    private String weather;
    private String trackCondition;
    private String trackDirection;
    private Integer horseCount;
    private String sessionNumber;
    private String meetingDay;
    private String startTime;
    private List<BigDecimal> prizeList = new ArrayList<>();
    private String raceClass;
    private String raceGrade;
    private String status;

    public RaceMetadata() {
    }

    public String getRaceId() {
        return raceId;
    }

    public void setRaceId(String raceId) {
        this.raceId = raceId;
    }

    public String getKaisaiId() {
        return kaisaiId;
    }

    public void setKaisaiId(String kaisaiId) {
        this.kaisaiId = kaisaiId;
    }

    public String getRaceNumber() {
        return raceNumber;
    }

    public void setRaceNumber(String raceNumber) {
        this.raceNumber = raceNumber;
    }

    public String getRaceName() {
        return raceName;
    }

    public void setRaceName(String raceName) {
        this.raceName = raceName;
    }

    public String getVenueName() {
        return venueName;
    }

    public void setVenueName(String venueName) {
        this.venueName = venueName;
    }

    public Integer getDistance() {
        return distance;
    }

    public void setDistance(Integer distance) {
        this.distance = distance;
    }

    public String getSurface() {
        return surface;
    }

    public void setSurface(String surface) {
        this.surface = surface;
    }

    public String getWeather() {
        return weather;
    }

    public void setWeather(String weather) {
        this.weather = weather;
    }

    public String getTrackCondition() {
        return trackCondition;
    }

    public void setTrackCondition(String trackCondition) {
        this.trackCondition = trackCondition;
    }

    public String getTrackDirection() {
        return trackDirection;
    }

    public void setTrackDirection(String trackDirection) {
        this.trackDirection = trackDirection;
    }

    public Integer getHorseCount() {
        return horseCount;
    }

    public void setHorseCount(Integer horseCount) {
        this.horseCount = horseCount;
    }

    public String getSessionNumber() {
        return sessionNumber;
    }

    public void setSessionNumber(String sessionNumber) {
        this.sessionNumber = sessionNumber;
    }

    public String getMeetingDay() {
        return meetingDay;
    }

    public void setMeetingDay(String meetingDay) {
        this.meetingDay = meetingDay;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public List<BigDecimal> getPrizeList() {
        return prizeList;
    }

    public void setPrizeList(List<BigDecimal> prizeList) {
        this.prizeList = prizeList != null ? prizeList : new ArrayList<>();
    }

    public String getRaceClass() {
        return raceClass;
    }

    public void setRaceClass(String raceClass) {
        this.raceClass = raceClass;
    }

    public String getRaceGrade() {
        return raceGrade;
    }

    public void setRaceGrade(String raceGrade) {
        this.raceGrade = raceGrade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RaceMetadata metadata = (RaceMetadata) o;
        return Objects.equals(raceId, metadata.raceId) && Objects.equals(raceName, metadata.raceName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(raceId, raceName);
    }

    @Override
    public String toString() {
        return "RaceMetadata{" +
                "raceId='" + raceId + '\'' +
                ", raceNumber='" + raceNumber + '\'' +
                ", raceName='" + raceName + '\'' +
                ", venueName='" + venueName + '\'' +
                ", distance=" + distance +
                ", surface='" + surface + '\'' +
                ", weather='" + weather + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
