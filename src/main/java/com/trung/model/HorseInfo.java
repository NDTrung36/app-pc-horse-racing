package com.trung.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class HorseInfo {
    private HorseProfile profile = new HorseProfile();
    private HorsePedigree pedigree = new HorsePedigree();
    private List<HorseRaceHistory> raceHistories = new ArrayList<>();

    public HorseInfo() {
    }

    public HorseProfile getProfile() {
        return profile;
    }

    public void setProfile(HorseProfile profile) {
        this.profile = profile != null ? profile : new HorseProfile();
    }

    public HorsePedigree getPedigree() {
        return pedigree;
    }

    public void setPedigree(HorsePedigree pedigree) {
        this.pedigree = pedigree != null ? pedigree : new HorsePedigree();
    }

    public List<HorseRaceHistory> getRaceHistories() {
        return raceHistories;
    }

    public void setRaceHistories(List<HorseRaceHistory> raceHistories) {
        this.raceHistories = raceHistories != null ? raceHistories : new ArrayList<>();
    }

    // Direct Delegate Getters for convenience
    public String getHorseId() {
        return profile.getHorseId();
    }

    public String getHorseName() {
        return profile.getHorseName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HorseInfo horseInfo = (HorseInfo) o;
        return Objects.equals(profile, horseInfo.profile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(profile);
    }

    @Override
    public String toString() {
        return "HorseInfo{" +
                "profile=" + profile +
                ", pedigree=" + pedigree +
                ", raceHistoriesCount=" + raceHistories.size() +
                '}';
    }
}
