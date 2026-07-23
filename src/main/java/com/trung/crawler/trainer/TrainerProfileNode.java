package com.trung.crawler.trainer;

public class TrainerProfileNode {
    private String rawTrainerId;
    private String rawNameText;
    private String rawKanjiName;
    private String rawKatakanaName;
    private String rawBirthdayAndRegion;
    private String rawBirthday;
    private String rawRegion;
    private String rawBirthplace;
    private String rawDebutYear;
    private String rawCareerWins;
    private String rawThisYearWins;
    private String rawCareerEarnings;
    private String rawThisYearEarnings;
    private String rawGradedWins;
    private String rawG1Wins;
    private String rawFirstWinText;
    private String rawFirstWinRaceHref;
    private String rawFirstWinHorseHref;

    public TrainerProfileNode() {
    }

    public String getRawTrainerId() {
        return rawTrainerId;
    }

    public void setRawTrainerId(String rawTrainerId) {
        this.rawTrainerId = rawTrainerId;
    }

    public String getRawNameText() {
        return rawNameText;
    }

    public void setRawNameText(String rawNameText) {
        this.rawNameText = rawNameText;
    }

    public String getRawKanjiName() {
        return rawKanjiName;
    }

    public void setRawKanjiName(String rawKanjiName) {
        this.rawKanjiName = rawKanjiName;
    }

    public String getRawKatakanaName() {
        return rawKatakanaName;
    }

    public void setRawKatakanaName(String rawKatakanaName) {
        this.rawKatakanaName = rawKatakanaName;
    }

    public String getRawBirthdayAndRegion() {
        return rawBirthdayAndRegion;
    }

    public void setRawBirthdayAndRegion(String rawBirthdayAndRegion) {
        this.rawBirthdayAndRegion = rawBirthdayAndRegion;
    }

    public String getRawBirthday() {
        return rawBirthday;
    }

    public void setRawBirthday(String rawBirthday) {
        this.rawBirthday = rawBirthday;
    }

    public String getRawRegion() {
        return rawRegion;
    }

    public void setRawRegion(String rawRegion) {
        this.rawRegion = rawRegion;
    }

    public String getRawBirthplace() {
        return rawBirthplace;
    }

    public void setRawBirthplace(String rawBirthplace) {
        this.rawBirthplace = rawBirthplace;
    }

    public String getRawDebutYear() {
        return rawDebutYear;
    }

    public void setRawDebutYear(String rawDebutYear) {
        this.rawDebutYear = rawDebutYear;
    }

    public String getRawCareerWins() {
        return rawCareerWins;
    }

    public void setRawCareerWins(String rawCareerWins) {
        this.rawCareerWins = rawCareerWins;
    }

    public String getRawThisYearWins() {
        return rawThisYearWins;
    }

    public void setRawThisYearWins(String rawThisYearWins) {
        this.rawThisYearWins = rawThisYearWins;
    }

    public String getRawCareerEarnings() {
        return rawCareerEarnings;
    }

    public void setRawCareerEarnings(String rawCareerEarnings) {
        this.rawCareerEarnings = rawCareerEarnings;
    }

    public String getRawThisYearEarnings() {
        return rawThisYearEarnings;
    }

    public void setRawThisYearEarnings(String rawThisYearEarnings) {
        this.rawThisYearEarnings = rawThisYearEarnings;
    }

    public String getRawGradedWins() {
        return rawGradedWins;
    }

    public void setRawGradedWins(String rawGradedWins) {
        this.rawGradedWins = rawGradedWins;
    }

    public String getRawG1Wins() {
        return rawG1Wins;
    }

    public void setRawG1Wins(String rawG1Wins) {
        this.rawG1Wins = rawG1Wins;
    }

    public String getRawFirstWinText() {
        return rawFirstWinText;
    }

    public void setRawFirstWinText(String rawFirstWinText) {
        this.rawFirstWinText = rawFirstWinText;
    }

    public String getRawFirstWinRaceHref() {
        return rawFirstWinRaceHref;
    }

    public void setRawFirstWinRaceHref(String rawFirstWinRaceHref) {
        this.rawFirstWinRaceHref = rawFirstWinRaceHref;
    }

    public String getRawFirstWinHorseHref() {
        return rawFirstWinHorseHref;
    }

    public void setRawFirstWinHorseHref(String rawFirstWinHorseHref) {
        this.rawFirstWinHorseHref = rawFirstWinHorseHref;
    }

    @Override
    public String toString() {
        return "TrainerProfileNode{" +
                "rawTrainerId='" + rawTrainerId + '\'' +
                ", rawKanjiName='" + rawKanjiName + '\'' +
                ", rawKatakanaName='" + rawKatakanaName + '\'' +
                ", rawBirthday='" + rawBirthday + '\'' +
                ", rawRegion='" + rawRegion + '\'' +
                '}';
    }
}
