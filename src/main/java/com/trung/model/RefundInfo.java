package com.trung.model;

import java.math.BigDecimal;
import java.util.Objects;

public class RefundInfo {
    private String ticketType;
    private String horseNumbers;
    private BigDecimal payoutAmount;
    private String popularityRank;

    public RefundInfo() {
    }

    public RefundInfo(String ticketType, String horseNumbers, BigDecimal payoutAmount, String popularityRank) {
        this.ticketType = ticketType;
        this.horseNumbers = horseNumbers;
        this.payoutAmount = payoutAmount;
        this.popularityRank = popularityRank;
    }

    public String getTicketType() {
        return ticketType;
    }

    public void setTicketType(String ticketType) {
        this.ticketType = ticketType;
    }

    public String getHorseNumbers() {
        return horseNumbers;
    }

    public void setHorseNumbers(String horseNumbers) {
        this.horseNumbers = horseNumbers;
    }

    public BigDecimal getPayoutAmount() {
        return payoutAmount;
    }

    public void setPayoutAmount(BigDecimal payoutAmount) {
        this.payoutAmount = payoutAmount;
    }

    public String getPopularityRank() {
        return popularityRank;
    }

    public void setPopularityRank(String popularityRank) {
        this.popularityRank = popularityRank;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RefundInfo that = (RefundInfo) o;
        return Objects.equals(ticketType, that.ticketType) && Objects.equals(horseNumbers, that.horseNumbers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketType, horseNumbers);
    }

    @Override
    public String toString() {
        return "RefundInfo{" +
                "ticketType='" + ticketType + '\'' +
                ", horseNumbers='" + horseNumbers + '\'' +
                ", payoutAmount=" + payoutAmount +
                ", popularityRank='" + popularityRank + '\'' +
                '}';
    }
}
