package com.trung.crawler.calendar;

public final class CalendarLinkNode {
    private final String rawHref;
    private final String jyoName;

    public CalendarLinkNode(String rawHref, String jyoName) {
        this.rawHref = rawHref;
        this.jyoName = jyoName;
    }

    public String getRawHref() {
        return rawHref;
    }

    public String getJyoName() {
        return jyoName;
    }

    @Override
    public String toString() {
        return "CalendarLinkNode{" +
                "rawHref='" + rawHref + '\'' +
                ", jyoName='" + jyoName + '\'' +
                '}';
    }
}
