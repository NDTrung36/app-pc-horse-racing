package com.trung.crawler.race;

import java.util.ArrayList;
import java.util.List;

public class RaceNode {
    private String rawRaceId;
    private String rawKaisaiId;
    private String rawRaceNumber;
    private String rawRaceName;
    private String rawStartTime;
    private String rawDistanceSurface;
    private String rawDirection;
    private String rawWeatherText;
    private String rawWeatherIconClass;
    private String rawTrackCondition;
    private String rawVenueSessionDay;
    private String rawRaceClassAge;
    private String rawHorseCount;
    private String rawPrize;
    private String rawStatus;
    private List<RaceResultRowNode> rawResultRows = new ArrayList<>();
    private List<RefundNode> rawRefundNodes = new ArrayList<>();
    private List<CornerNode> rawCornerNodes = new ArrayList<>();

    public RaceNode() {
    }

    public String getRawRaceId() {
        return rawRaceId;
    }

    public void setRawRaceId(String rawRaceId) {
        this.rawRaceId = rawRaceId;
    }

    public String getRawKaisaiId() {
        return rawKaisaiId;
    }

    public void setRawKaisaiId(String rawKaisaiId) {
        this.rawKaisaiId = rawKaisaiId;
    }

    public String getRawRaceNumber() {
        return rawRaceNumber;
    }

    public void setRawRaceNumber(String rawRaceNumber) {
        this.rawRaceNumber = rawRaceNumber;
    }

    public String getRawRaceName() {
        return rawRaceName;
    }

    public void setRawRaceName(String rawRaceName) {
        this.rawRaceName = rawRaceName;
    }

    public String getRawStartTime() {
        return rawStartTime;
    }

    public void setRawStartTime(String rawStartTime) {
        this.rawStartTime = rawStartTime;
    }

    public String getRawDistanceSurface() {
        return rawDistanceSurface;
    }

    public void setRawDistanceSurface(String rawDistanceSurface) {
        this.rawDistanceSurface = rawDistanceSurface;
    }

    public String getRawDirection() {
        return rawDirection;
    }

    public void setRawDirection(String rawDirection) {
        this.rawDirection = rawDirection;
    }

    public String getRawWeatherText() {
        return rawWeatherText;
    }

    public void setRawWeatherText(String rawWeatherText) {
        this.rawWeatherText = rawWeatherText;
    }

    public String getRawWeatherIconClass() {
        return rawWeatherIconClass;
    }

    public void setRawWeatherIconClass(String rawWeatherIconClass) {
        this.rawWeatherIconClass = rawWeatherIconClass;
    }

    public String getRawTrackCondition() {
        return rawTrackCondition;
    }

    public void setRawTrackCondition(String rawTrackCondition) {
        this.rawTrackCondition = rawTrackCondition;
    }

    public String getRawVenueSessionDay() {
        return rawVenueSessionDay;
    }

    public void setRawVenueSessionDay(String rawVenueSessionDay) {
        this.rawVenueSessionDay = rawVenueSessionDay;
    }

    public String getRawRaceClassAge() {
        return rawRaceClassAge;
    }

    public void setRawRaceClassAge(String rawRaceClassAge) {
        this.rawRaceClassAge = rawRaceClassAge;
    }

    public String getRawHorseCount() {
        return rawHorseCount;
    }

    public void setRawHorseCount(String rawHorseCount) {
        this.rawHorseCount = rawHorseCount;
    }

    public String getRawPrize() {
        return rawPrize;
    }

    public void setRawPrize(String rawPrize) {
        this.rawPrize = rawPrize;
    }

    public String getRawStatus() {
        return rawStatus;
    }

    public void setRawStatus(String rawStatus) {
        this.rawStatus = rawStatus;
    }

    public List<RaceResultRowNode> getRawResultRows() {
        return rawResultRows;
    }

    public void setRawResultRows(List<RaceResultRowNode> rawResultRows) {
        this.rawResultRows = rawResultRows != null ? rawResultRows : new ArrayList<>();
    }

    public List<RefundNode> getRawRefundNodes() {
        return rawRefundNodes;
    }

    public void setRawRefundNodes(List<RefundNode> rawRefundNodes) {
        this.rawRefundNodes = rawRefundNodes != null ? rawRefundNodes : new ArrayList<>();
    }

    public List<CornerNode> getRawCornerNodes() {
        return rawCornerNodes;
    }

    public void setRawCornerNodes(List<CornerNode> rawCornerNodes) {
        this.rawCornerNodes = rawCornerNodes != null ? rawCornerNodes : new ArrayList<>();
    }
}
