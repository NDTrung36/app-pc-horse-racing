package com.trung.crawler.calendar;

//Đối tượng DTO lưu dữ liệu thẻ link thô trích xuất từ HTML: rawHref, jyoName, parentText, elementText
public class CalendarLinkNode {
    private final String rawHref;
    private final String jyoName;
    private final String parentText;
    private final String elementText;

    public CalendarLinkNode(String rawHref, String jyoName, String parentText, String elementText) {
        this.rawHref = rawHref;
        this.jyoName = jyoName;
        this.parentText = parentText;
        this.elementText = elementText;
    }

    public String getRawHref() {
        return rawHref;
    }

    public String getJyoName() {
        return jyoName;
    }

    public String getParentText() {
        return parentText;
    }

    public String getElementText() {
        return elementText;
    }

    @Override
    public String toString() {
        return "CalendarLinkNode{" +
                "rawHref='" + rawHref + '\'' +
                ", jyoName='" + jyoName + '\'' +
                ", parentText='" + parentText + '\'' +
                ", elementText='" + elementText + '\'' +
                '}';
    }
}
