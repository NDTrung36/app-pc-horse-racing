package com.trung.crawler.race;

public class CornerNode {
    private String rawCornerName;
    private String rawPassingOrder;

    public CornerNode() {
    }

    public CornerNode(String rawCornerName, String rawPassingOrder) {
        this.rawCornerName = rawCornerName;
        this.rawPassingOrder = rawPassingOrder;
    }

    public String getRawCornerName() {
        return rawCornerName;
    }

    public void setRawCornerName(String rawCornerName) {
        this.rawCornerName = rawCornerName;
    }

    public String getRawPassingOrder() {
        return rawPassingOrder;
    }

    public void setRawPassingOrder(String rawPassingOrder) {
        this.rawPassingOrder = rawPassingOrder;
    }
}
