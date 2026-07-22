package com.trung.model;

import java.util.Objects;

public class RaceResultRow {
    private String finishPosition;
    private String gate;
    private String horseNumber;
    private String horseName;
    private String horseUrl;
    private String sexAge;
    private String jockeyName;
    private String jockeyWeight;
    private String time;
    private String margin;
    private String popularity;
    private String odds;
    private String last3F;
    private String trainerName;
    private String trainerRegion;
    private String trainerUrl;
    private String horseWeight;
    private String horseWeightChange;

    public RaceResultRow() {
    }

    public String getFinishPosition() {
        return finishPosition;
    }

    public void setFinishPosition(String finishPosition) {
        this.finishPosition = finishPosition;
    }

    public String getGate() {
        return gate;
    }

    public void setGate(String gate) {
        this.gate = gate;
    }

    public String getHorseNumber() {
        return horseNumber;
    }

    public void setHorseNumber(String horseNumber) {
        this.horseNumber = horseNumber;
    }

    public String getHorseName() {
        return horseName;
    }

    public void setHorseName(String horseName) {
        this.horseName = horseName;
    }

    public String getHorseUrl() {
        return horseUrl;
    }

    public void setHorseUrl(String horseUrl) {
        this.horseUrl = horseUrl;
    }

    public String getSexAge() {
        return sexAge;
    }

    public void setSexAge(String sexAge) {
        this.sexAge = sexAge;
    }

    public String getJockeyName() {
        return jockeyName;
    }

    public void setJockeyName(String jockeyName) {
        this.jockeyName = jockeyName;
    }

    public String getJockeyWeight() {
        return jockeyWeight;
    }

    public void setJockeyWeight(String jockeyWeight) {
        this.jockeyWeight = jockeyWeight;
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

    public String getPopularity() {
        return popularity;
    }

    public void setPopularity(String popularity) {
        this.popularity = popularity;
    }

    public String getOdds() {
        return odds;
    }

    public void setOdds(String odds) {
        this.odds = odds;
    }

    public String getLast3F() {
        return last3F;
    }

    public void setLast3F(String last3F) {
        this.last3F = last3F;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    public String getTrainerRegion() {
        return trainerRegion;
    }

    public void setTrainerRegion(String trainerRegion) {
        this.trainerRegion = trainerRegion;
    }

    public String getTrainerUrl() {
        return trainerUrl;
    }

    public void setTrainerUrl(String trainerUrl) {
        this.trainerUrl = trainerUrl;
    }

    public String getHorseWeight() {
        return horseWeight;
    }

    public void setHorseWeight(String horseWeight) {
        this.horseWeight = horseWeight;
    }

    public String getHorseWeightChange() {
        return horseWeightChange;
    }

    public void setHorseWeightChange(String horseWeightChange) {
        this.horseWeightChange = horseWeightChange;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RaceResultRow that = (RaceResultRow) o;
        return Objects.equals(finishPosition, that.finishPosition) &&
                Objects.equals(horseNumber, that.horseNumber) &&
                Objects.equals(horseName, that.horseName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(finishPosition, horseNumber, horseName);
    }

    @Override
    public String toString() {
        return "RaceResultRow{" +
                "finishPosition='" + finishPosition + '\'' +
                ", gate='" + gate + '\'' +
                ", horseNumber='" + horseNumber + '\'' +
                ", horseName='" + horseName + '\'' +
                ", jockeyName='" + jockeyName + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}
