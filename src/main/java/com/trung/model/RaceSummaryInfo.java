package com.trung.model;

import java.util.Objects;

public class RaceSummaryInfo {
    private final String raceId;
    private final String raceUrl;
    private final String raceNumber;
    private final String raceName;
    private final String rawTitle;
    private final String startTime;
    private final String distanceText;
    private final Integer distanceMeters;
    private final String surfaceType;
    private final String venueName;
    private final String venueCode;
    private final String weatherText;
    private final String trackConditionText;

    public RaceSummaryInfo(String raceId, String raceUrl, String raceNumber, String raceName, String rawTitle,
                           String startTime, String distanceText, Integer distanceMeters, String surfaceType,
                           String venueName, String venueCode, String weatherText, String trackConditionText) {
        this.raceId = raceId;
        this.raceUrl = raceUrl;
        this.raceNumber = raceNumber;
        this.raceName = raceName;
        this.rawTitle = rawTitle;
        this.startTime = startTime;
        this.distanceText = distanceText;
        this.distanceMeters = distanceMeters;
        this.surfaceType = surfaceType;
        this.venueName = venueName;
        this.venueCode = venueCode;
        this.weatherText = weatherText;
        this.trackConditionText = trackConditionText;
    }

    public String getRaceId() {
        return raceId;
    }

    public String getRaceUrl() {
        return raceUrl;
    }

    public String getRaceNumber() {
        return raceNumber;
    }

    public String getRaceName() {
        return raceName;
    }

    public String getRawTitle() {
        return rawTitle;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getDistanceText() {
        return distanceText;
    }

    public Integer getDistanceMeters() {
        return distanceMeters;
    }

    public String getSurfaceType() {
        return surfaceType;
    }

    public String getVenueName() {
        return venueName;
    }

    public String getVenueCode() {
        return venueCode;
    }

    public String getWeatherText() {
        return weatherText;
    }

    public String getTrackConditionText() {
        return trackConditionText;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RaceSummaryInfo)) {
            return false;
        }
        RaceSummaryInfo that = (RaceSummaryInfo) o;
        if (isBlank(raceId) && isBlank(that.raceId)) {
            return Objects.equals(raceUrl, that.raceUrl);
        }
        return Objects.equals(raceId, that.raceId);
    }

    @Override
    public int hashCode() {
        if (isBlank(raceId)) {
            return Objects.hash(raceUrl);
        }
        return Objects.hash(raceId);
    }

    @Override
    public String toString() {
        return "RaceSummaryInfo{" +
                "raceId='" + raceId + '\'' +
                ", raceUrl='" + raceUrl + '\'' +
                ", raceNumber='" + raceNumber + '\'' +
                ", raceName='" + raceName + '\'' +
                ", rawTitle='" + rawTitle + '\'' +
                ", startTime='" + startTime + '\'' +
                ", distanceText='" + distanceText + '\'' +
                ", distanceMeters=" + distanceMeters +
                ", surfaceType='" + surfaceType + '\'' +
                ", venueName='" + venueName + '\'' +
                ", venueCode='" + venueCode + '\'' +
                ", weatherText='" + weatherText + '\'' +
                ", trackConditionText='" + trackConditionText + '\'' +
                '}';
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
