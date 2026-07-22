package com.trung.model;

import java.util.Objects;

public class CornerInfo {
    private String cornerName;
    private String passingOrder;

    public CornerInfo() {
    }

    public CornerInfo(String cornerName, String passingOrder) {
        this.cornerName = cornerName;
        this.passingOrder = passingOrder;
    }

    public String getCornerName() {
        return cornerName;
    }

    public void setCornerName(String cornerName) {
        this.cornerName = cornerName;
    }

    public String getPassingOrder() {
        return passingOrder;
    }

    public void setPassingOrder(String passingOrder) {
        this.passingOrder = passingOrder;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CornerInfo that = (CornerInfo) o;
        return Objects.equals(cornerName, that.cornerName) && Objects.equals(passingOrder, that.passingOrder);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cornerName, passingOrder);
    }

    @Override
    public String toString() {
        return "CornerInfo{" +
                "cornerName='" + cornerName + '\'' +
                ", passingOrder='" + passingOrder + '\'' +
                '}';
    }
}
