package com.trung.crawler.race_list;

import java.util.Objects;

public class RaceSummaryNode {
    private final String rawHref;
    private final String raceUrl;
    private final String raceId;
    private final String raceNumber;
    private final String raceName;
    private final String rawTitle;
    private final String startTime;
    private final String distanceText;
    private final String surfaceText;
    private final String venueName;
    private final String venueCode;
    private final String weatherText;
    private final String trackConditionText;

    public RaceSummaryNode(String rawHref, String raceUrl, String raceId, String raceNumber, String raceName,
                           String rawTitle, String startTime, String distanceText, String surfaceText,
                           String venueName, String venueCode, String weatherText, String trackConditionText) {
        this.rawHref = rawHref;
        this.raceUrl = raceUrl;
        this.raceId = raceId;
        this.raceNumber = raceNumber;
        this.raceName = raceName;
        this.rawTitle = rawTitle;
        this.startTime = startTime;
        this.distanceText = distanceText;
        this.surfaceText = surfaceText;
        this.venueName = venueName;
        this.venueCode = venueCode;
        this.weatherText = weatherText;
        this.trackConditionText = trackConditionText;
    }

    public String getRawHref() {
        return rawHref;
    }

    public String getRaceUrl() {
        return raceUrl;
    }

    public String getRaceId() {
        return raceId;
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

    public String getSurfaceText() {
        return surfaceText;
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
        if (!(o instanceof RaceSummaryNode)) {
            return false;
        }
        RaceSummaryNode that = (RaceSummaryNode) o;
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
        return "RaceSummaryNode{" +
                "rawHref='" + rawHref + '\'' +
                ", raceUrl='" + raceUrl + '\'' +
                ", raceId='" + raceId + '\'' +
                ", raceNumber='" + raceNumber + '\'' +
                ", raceName='" + raceName + '\'' +
                ", rawTitle='" + rawTitle + '\'' +
                ", startTime='" + startTime + '\'' +
                ", distanceText='" + distanceText + '\'' +
                ", surfaceText='" + surfaceText + '\'' +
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
