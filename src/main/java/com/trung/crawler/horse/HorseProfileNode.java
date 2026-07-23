package com.trung.crawler.horse;

public class HorseProfileNode {
    private String horseId;
    private String horseName;
    private String rawSexAgeColor;
    private String rawBirthday;
    private String rawTrainerText;
    private String rawTrainerHref;
    private String rawOwnerText;
    private String rawOwnerHref;
    private String rawBreederText;
    private String rawBreederHref;
    private String rawOrigin;
    private String rawAuctionPrice;
    private String rawCareer;
    private String rawJraEarnings;
    private String rawNarEarnings;

    public HorseProfileNode() {
    }

    public String getHorseId() {
        return horseId;
    }

    public void setHorseId(String horseId) {
        this.horseId = horseId;
    }

    public String getHorseName() {
        return horseName;
    }

    public void setHorseName(String horseName) {
        this.horseName = horseName;
    }

    public String getRawSexAgeColor() {
        return rawSexAgeColor;
    }

    public void setRawSexAgeColor(String rawSexAgeColor) {
        this.rawSexAgeColor = rawSexAgeColor;
    }

    public String getRawBirthday() {
        return rawBirthday;
    }

    public void setRawBirthday(String rawBirthday) {
        this.rawBirthday = rawBirthday;
    }

    public String getRawTrainerText() {
        return rawTrainerText;
    }

    public void setRawTrainerText(String rawTrainerText) {
        this.rawTrainerText = rawTrainerText;
    }

    public String getRawTrainerHref() {
        return rawTrainerHref;
    }

    public void setRawTrainerHref(String rawTrainerHref) {
        this.rawTrainerHref = rawTrainerHref;
    }

    public String getRawOwnerText() {
        return rawOwnerText;
    }

    public void setRawOwnerText(String rawOwnerText) {
        this.rawOwnerText = rawOwnerText;
    }

    public String getRawOwnerHref() {
        return rawOwnerHref;
    }

    public void setRawOwnerHref(String rawOwnerHref) {
        this.rawOwnerHref = rawOwnerHref;
    }

    public String getRawBreederText() {
        return rawBreederText;
    }

    public void setRawBreederText(String rawBreederText) {
        this.rawBreederText = rawBreederText;
    }

    public String getRawBreederHref() {
        return rawBreederHref;
    }

    public void setRawBreederHref(String rawBreederHref) {
        this.rawBreederHref = rawBreederHref;
    }

    public String getRawOrigin() {
        return rawOrigin;
    }

    public void setRawOrigin(String rawOrigin) {
        this.rawOrigin = rawOrigin;
    }

    public String getRawAuctionPrice() {
        return rawAuctionPrice;
    }

    public void setRawAuctionPrice(String rawAuctionPrice) {
        this.rawAuctionPrice = rawAuctionPrice;
    }

    public String getRawCareer() {
        return rawCareer;
    }

    public void setRawCareer(String rawCareer) {
        this.rawCareer = rawCareer;
    }

    public String getRawJraEarnings() {
        return rawJraEarnings;
    }

    public void setRawJraEarnings(String rawJraEarnings) {
        this.rawJraEarnings = rawJraEarnings;
    }

    public String getRawNarEarnings() {
        return rawNarEarnings;
    }

    public void setRawNarEarnings(String rawNarEarnings) {
        this.rawNarEarnings = rawNarEarnings;
    }

    @Override
    public String toString() {
        return "HorseProfileNode{" +
                "horseId='" + horseId + '\'' +
                ", horseName='" + horseName + '\'' +
                ", rawSexAgeColor='" + rawSexAgeColor + '\'' +
                ", rawBirthday='" + rawBirthday + '\'' +
                '}';
    }
}
