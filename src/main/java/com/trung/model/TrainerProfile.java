package com.trung.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class TrainerProfile {
    private String trainerId;
    private String kanjiName;
    private String katakanaName;
    private LocalDate birthday;
    private String region;
    private String birthplace;
    private Integer debutYear;
    private Integer careerWins;
    private Integer thisYearWins;
    private BigDecimal careerEarnings;
    private BigDecimal thisYearEarnings;
    private Integer gradedWins;
    private Integer g1Wins;
    private String firstWinRaceId;
    private String firstWinHorseId;

    public TrainerProfile() {
    }

    public String getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }

    public String getKanjiName() {
        return kanjiName;
    }

    public void setKanjiName(String kanjiName) {
        this.kanjiName = kanjiName;
    }

    public String getKatakanaName() {
        return katakanaName;
    }

    public void setKatakanaName(String katakanaName) {
        this.katakanaName = katakanaName;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getBirthplace() {
        return birthplace;
    }

    public void setBirthplace(String birthplace) {
        this.birthplace = birthplace;
    }

    public Integer getDebutYear() {
        return debutYear;
    }

    public void setDebutYear(Integer debutYear) {
        this.debutYear = debutYear;
    }

    public Integer getCareerWins() {
        return careerWins;
    }

    public void setCareerWins(Integer careerWins) {
        this.careerWins = careerWins;
    }

    public Integer getThisYearWins() {
        return thisYearWins;
    }

    public void setThisYearWins(Integer thisYearWins) {
        this.thisYearWins = thisYearWins;
    }

    public BigDecimal getCareerEarnings() {
        return careerEarnings;
    }

    public void setCareerEarnings(BigDecimal careerEarnings) {
        this.careerEarnings = careerEarnings;
    }

    public BigDecimal getThisYearEarnings() {
        return thisYearEarnings;
    }

    public void setThisYearEarnings(BigDecimal thisYearEarnings) {
        this.thisYearEarnings = thisYearEarnings;
    }

    public Integer getGradedWins() {
        return gradedWins;
    }

    public void setGradedWins(Integer gradedWins) {
        this.gradedWins = gradedWins;
    }

    public Integer getG1Wins() {
        return g1Wins;
    }

    public void setG1Wins(Integer g1Wins) {
        this.g1Wins = g1Wins;
    }

    public String getFirstWinRaceId() {
        return firstWinRaceId;
    }

    public void setFirstWinRaceId(String firstWinRaceId) {
        this.firstWinRaceId = firstWinRaceId;
    }

    public String getFirstWinHorseId() {
        return firstWinHorseId;
    }

    public void setFirstWinHorseId(String firstWinHorseId) {
        this.firstWinHorseId = firstWinHorseId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrainerProfile profile = (TrainerProfile) o;
        return Objects.equals(trainerId, profile.trainerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trainerId);
    }

    @Override
    public String toString() {
        return "TrainerProfile{" +
                "trainerId='" + trainerId + '\'' +
                ", kanjiName='" + kanjiName + '\'' +
                ", katakanaName='" + katakanaName + '\'' +
                ", birthday=" + birthday +
                ", region='" + region + '\'' +
                ", careerWins=" + careerWins +
                '}';
    }
}
