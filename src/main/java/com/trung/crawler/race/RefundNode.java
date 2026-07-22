package com.trung.crawler.race;

public class RefundNode {
    private String rawTicketType;
    private String rawHorseNumbers;
    private String rawPayoutAmount;
    private String rawPopularityRank;

    public RefundNode() {
    }

    public RefundNode(String rawTicketType, String rawHorseNumbers, String rawPayoutAmount, String rawPopularityRank) {
        this.rawTicketType = rawTicketType;
        this.rawHorseNumbers = rawHorseNumbers;
        this.rawPayoutAmount = rawPayoutAmount;
        this.rawPopularityRank = rawPopularityRank;
    }

    public String getRawTicketType() {
        return rawTicketType;
    }

    public void setRawTicketType(String rawTicketType) {
        this.rawTicketType = rawTicketType;
    }

    public String getRawHorseNumbers() {
        return rawHorseNumbers;
    }

    public void setRawHorseNumbers(String rawHorseNumbers) {
        this.rawHorseNumbers = rawHorseNumbers;
    }

    public String getRawPayoutAmount() {
        return rawPayoutAmount;
    }

    public void setRawPayoutAmount(String rawPayoutAmount) {
        this.rawPayoutAmount = rawPayoutAmount;
    }

    public String getRawPopularityRank() {
        return rawPopularityRank;
    }

    public void setRawPopularityRank(String rawPopularityRank) {
        this.rawPopularityRank = rawPopularityRank;
    }
}
