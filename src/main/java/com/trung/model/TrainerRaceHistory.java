package com.trung.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class TrainerRaceHistory {
    private String raceId;
    private String raceName;
    private LocalDate date;
    private String venue;
    private String weather;
    private Integer raceNumber;
    private Integer runnerCount;
    private Integer gateNumber;
    private Integer horseNumber;
    private String horseId;
    private String horseName;
    private String jockeyId;
    private String jockeyName;
    private BigDecimal weightCarried;
    private String distance;
    private String trackCondition;
    private String finish;
    private String time;
    private String margin;
    private String cornerPassingOrder;
    private String finalFurlongTime;
    private String horseWeight;
    private String winnerId;
    private String winnerName;
    private BigDecimal prizeMoney;

    public TrainerRaceHistory() {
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

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getWeather() {
        return weather;
    }

    public void setWeather(String weather) {
        this.weather = weather;
    }

    public Integer getRaceNumber() {
        return raceNumber;
    }

    public void setRaceNumber(Integer raceNumber) {
        this.raceNumber = raceNumber;
    }

    public Integer getRunnerCount() {
        return runnerCount;
    }

    public void setRunnerCount(Integer runnerCount) {
        this.runnerCount = runnerCount;
    }

    public Integer getGateNumber() {
        return gateNumber;
    }

    public void setGateNumber(Integer gateNumber) {
        this.gateNumber = gateNumber;
    }

    public Integer getHorseNumber() {
        return horseNumber;
    }

    public void setHorseNumber(Integer horseNumber) {
        this.horseNumber = horseNumber;
    }

    public String getHorseId() {
        return horseId;
    }

    public void setHorseId(String horseId) {
        this.horseId = horseId;
    }

    public String getHorseName() {
        return horseName;
    }

    public void setHorseName(String horseName) {
        this.horseName = horseName;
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

    public BigDecimal getWeightCarried() {
        return weightCarried;
    }

    public void setWeightCarried(BigDecimal weightCarried) {
        this.weightCarried = weightCarried;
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

    public String getFinish() {
        return finish;
    }

    public void setFinish(String finish) {
        this.finish = finish;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getMargin() {
        return margin;
    }

    public void setMargin(String margin) {
        this.margin = margin;
    }

    public String getCornerPassingOrder() {
        return cornerPassingOrder;
    }

    public void setCornerPassingOrder(String cornerPassingOrder) {
        this.cornerPassingOrder = cornerPassingOrder;
    }

    public String getFinalFurlongTime() {
        return finalFurlongTime;
    }

    public void setFinalFurlongTime(String finalFurlongTime) {
        this.finalFurlongTime = finalFurlongTime;
    }

    public String getHorseWeight() {
        return horseWeight;
    }

    public void setHorseWeight(String horseWeight) {
        this.horseWeight = horseWeight;
    }

    public String getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }

    public BigDecimal getPrizeMoney() {
        return prizeMoney;
    }

    public void setPrizeMoney(BigDecimal prizeMoney) {
        this.prizeMoney = prizeMoney;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrainerRaceHistory that = (TrainerRaceHistory) o;
        return Objects.equals(raceId, that.raceId) && Objects.equals(horseId, that.horseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(raceId, horseId);
    }

    @Override
    public String toString() {
        return "TrainerRaceHistory{" +
                "raceId='" + raceId + '\'' +
                ", raceName='" + raceName + '\'' +
                ", date=" + date +
                ", horseName='" + horseName + '\'' +
                ", finish='" + finish + '\'' +
                '}';
    }
}
