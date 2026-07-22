package com.trung.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RaceInfo {
    private RaceMetadata metadata = new RaceMetadata();
    private List<RaceResultRow> resultRows = new ArrayList<>();
    private List<RefundInfo> refundInfos = new ArrayList<>();
    private List<CornerInfo> cornerInfos = new ArrayList<>();

    public RaceInfo() {
    }

    public RaceMetadata getMetadata() {
        return metadata;
    }

    public void setMetadata(RaceMetadata metadata) {
        this.metadata = metadata != null ? metadata : new RaceMetadata();
    }

    public List<RaceResultRow> getResultRows() {
        return resultRows;
    }

    public void setResultRows(List<RaceResultRow> resultRows) {
        this.resultRows = resultRows != null ? resultRows : new ArrayList<>();
    }

    public List<RefundInfo> getRefundInfos() {
        return refundInfos;
    }

    public void setRefundInfos(List<RefundInfo> refundInfos) {
        this.refundInfos = refundInfos != null ? refundInfos : new ArrayList<>();
    }

    public List<CornerInfo> getCornerInfos() {
        return cornerInfos;
    }

    public void setCornerInfos(List<CornerInfo> cornerInfos) {
        this.cornerInfos = cornerInfos != null ? cornerInfos : new ArrayList<>();
    }

    // Direct Delegate Getters & Setters for Metadata Compatibility
    public String getRaceId() { return metadata.getRaceId(); }
    public void setRaceId(String raceId) { metadata.setRaceId(raceId); }

    public String getKaisaiId() { return metadata.getKaisaiId(); }
    public void setKaisaiId(String kaisaiId) { metadata.setKaisaiId(kaisaiId); }

    public String getRaceNumber() { return metadata.getRaceNumber(); }
    public void setRaceNumber(String raceNumber) { metadata.setRaceNumber(raceNumber); }

    public String getRaceName() { return metadata.getRaceName(); }
    public void setRaceName(String raceName) { metadata.setRaceName(raceName); }

    public String getVenueName() { return metadata.getVenueName(); }
    public void setVenueName(String venueName) { metadata.setVenueName(venueName); }

    public Integer getDistance() { return metadata.getDistance(); }
    public void setDistance(Integer distance) { metadata.setDistance(distance); }

    public String getSurface() { return metadata.getSurface(); }
    public void setSurface(String surface) { metadata.setSurface(surface); }

    public String getWeather() { return metadata.getWeather(); }
    public void setWeather(String weather) { metadata.setWeather(weather); }

    public String getTrackCondition() { return metadata.getTrackCondition(); }
    public void setTrackCondition(String trackCondition) { metadata.setTrackCondition(trackCondition); }

    public String getTrackDirection() { return metadata.getTrackDirection(); }
    public void setTrackDirection(String trackDirection) { metadata.setTrackDirection(trackDirection); }

    public Integer getHorseCount() { return metadata.getHorseCount(); }
    public void setHorseCount(Integer horseCount) { metadata.setHorseCount(horseCount); }

    public String getSessionNumber() { return metadata.getSessionNumber(); }
    public void setSessionNumber(String sessionNumber) { metadata.setSessionNumber(sessionNumber); }

    public String getMeetingDay() { return metadata.getMeetingDay(); }
    public void setMeetingDay(String meetingDay) { metadata.setMeetingDay(meetingDay); }

    public String getStartTime() { return metadata.getStartTime(); }
    public void setStartTime(String startTime) { metadata.setStartTime(startTime); }

    public List<BigDecimal> getPrizeList() { return metadata.getPrizeList(); }
    public void setPrizeList(List<BigDecimal> prizeList) { metadata.setPrizeList(prizeList); }

    public String getRaceClass() { return metadata.getRaceClass(); }
    public void setRaceClass(String raceClass) { metadata.setRaceClass(raceClass); }

    public String getRaceGrade() { return metadata.getRaceGrade(); }
    public void setRaceGrade(String raceGrade) { metadata.setRaceGrade(raceGrade); }

    public String getStatus() { return metadata.getStatus(); }
    public void setStatus(String status) { metadata.setStatus(status); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RaceInfo raceInfo = (RaceInfo) o;
        return Objects.equals(metadata, raceInfo.metadata);
    }

    @Override
    public int hashCode() {
        return Objects.hash(metadata);
    }

    @Override
    public String toString() {
        return "RaceInfo{" +
                "metadata=" + metadata +
                ", resultRowsCount=" + resultRows.size() +
                ", refundInfosCount=" + refundInfos.size() +
                ", cornerInfosCount=" + cornerInfos.size() +
                '}';
    }
}
