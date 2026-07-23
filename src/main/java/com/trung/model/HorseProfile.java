package com.trung.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class HorseProfile {
    private String horseId;
    private String horseName;
    private LocalDate birthday;
    private String sex;
    private String age;
    private String coatColor;
    private String trainerId;
    private String trainerName;
    private String ownerId;
    private String ownerName;
    private String breederId;
    private String breederName;
    private String origin;
    private String auctionPrice;
    private String career;
    private BigDecimal jraEarnings;
    private BigDecimal narEarnings;

    public HorseProfile() {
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

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getCoatColor() {
        return coatColor;
    }

    public void setCoatColor(String coatColor) {
        this.coatColor = coatColor;
    }

    public String getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getBreederId() {
        return breederId;
    }

    public void setBreederId(String breederId) {
        this.breederId = breederId;
    }

    public String getBreederName() {
        return breederName;
    }

    public void setBreederName(String breederName) {
        this.breederName = breederName;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getAuctionPrice() {
        return auctionPrice;
    }

    public void setAuctionPrice(String auctionPrice) {
        this.auctionPrice = auctionPrice;
    }

    public String getCareer() {
        return career;
    }

    public void setCareer(String career) {
        this.career = career;
    }

    public BigDecimal getJraEarnings() {
        return jraEarnings;
    }

    public void setJraEarnings(BigDecimal jraEarnings) {
        this.jraEarnings = jraEarnings;
    }

    public BigDecimal getNarEarnings() {
        return narEarnings;
    }

    public void setNarEarnings(BigDecimal narEarnings) {
        this.narEarnings = narEarnings;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HorseProfile profile = (HorseProfile) o;
        return Objects.equals(horseId, profile.horseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(horseId);
    }

    @Override
    public String toString() {
        return "HorseProfile{" +
                "horseId='" + horseId + '\'' +
                ", horseName='" + horseName + '\'' +
                ", birthday=" + birthday +
                ", sex='" + sex + '\'' +
                ", age='" + age + '\'' +
                ", coatColor='" + coatColor + '\'' +
                ", trainerId='" + trainerId + '\'' +
                ", ownerId='" + ownerId + '\'' +
                ", breederId='" + breederId + '\'' +
                '}';
    }
}
