package com.trung.crawler.racelist;

import java.util.Objects;

public final class RaceLinkNode {
    private final String rawHref;
    private final String raceName;

    public RaceLinkNode(String rawHref, String raceName) {
        this.rawHref = rawHref;
        this.raceName = raceName;
    }

    public String getRawHref() {
        return rawHref;
    }

    public String getRaceName() {
        return raceName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RaceLinkNode that = (RaceLinkNode) o;
        return Objects.equals(rawHref, that.rawHref) && Objects.equals(raceName, that.raceName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rawHref, raceName);
    }

    @Override
    public String toString() {
        return "RaceLinkNode{" +
                "rawHref='" + rawHref + '\'' +
                ", raceName='" + raceName + '\'' +
                '}';
    }
}
