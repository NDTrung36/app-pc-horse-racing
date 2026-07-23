package com.trung.crawler.horse;

public class HorseRaceHistoryNode {
    private String rawRaceId;
    private String rawRaceName;
    private String rawRaceHref;
    private String rawDate;
    private String rawFinish;
    private String rawJockeyName;
    private String rawJockeyHref;
    private String rawDistance;
    private String rawTrackCondition;
    private String rawTime;

    public HorseRaceHistoryNode() {
    }

    public String getRawRaceId() {
        return rawRaceId;
    }

    public void setRawRaceId(String rawRaceId) {
        this.rawRaceId = rawRaceId;
    }

    public String getRawRaceName() {
        return rawRaceName;
    }

    public void setRawRaceName(String rawRaceName) {
        this.rawRaceName = rawRaceName;
    }

    public String getRawRaceHref() {
        return rawRaceHref;
    }

    public void setRawRaceHref(String rawRaceHref) {
        this.rawRaceHref = rawRaceHref;
    }

    public String getRawDate() {
        return rawDate;
    }

    public void setRawDate(String rawDate) {
        this.rawDate = rawDate;
    }

    public String getRawFinish() {
        return rawFinish;
    }

    public void setRawFinish(String rawFinish) {
        this.rawFinish = rawFinish;
    }

    public String getRawJockeyName() {
        return rawJockeyName;
    }

    public void setRawJockeyName(String rawJockeyName) {
        this.rawJockeyName = rawJockeyName;
    }

    public String getRawJockeyHref() {
        return rawJockeyHref;
    }

    public void setRawJockeyHref(String rawJockeyHref) {
        this.rawJockeyHref = rawJockeyHref;
    }

    public String getRawDistance() {
        return rawDistance;
    }

    public void setRawDistance(String rawDistance) {
        this.rawDistance = rawDistance;
    }

    public String getRawTrackCondition() {
        return rawTrackCondition;
    }

    public void setRawTrackCondition(String rawTrackCondition) {
        this.rawTrackCondition = rawTrackCondition;
    }

    public String getRawTime() {
        return rawTime;
    }

    public void setRawTime(String rawTime) {
        this.rawTime = rawTime;
    }

    @Override
    public String toString() {
        return "HorseRaceHistoryNode{" +
                "rawRaceId='" + rawRaceId + '\'' +
                ", rawRaceName='" + rawRaceName + '\'' +
                ", rawDate='" + rawDate + '\'' +
                ", rawFinish='" + rawFinish + '\'' +
                ", rawJockeyName='" + rawJockeyName + '\'' +
                '}';
    }
}
