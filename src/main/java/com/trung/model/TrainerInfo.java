package com.trung.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TrainerInfo {
    private TrainerProfile profile = new TrainerProfile();
    private List<TrainerRaceHistory> raceHistories = new ArrayList<>();

    public TrainerInfo() {
    }

    public TrainerProfile getProfile() {
        return profile;
    }

    public void setProfile(TrainerProfile profile) {
        this.profile = profile != null ? profile : new TrainerProfile();
    }

    public List<TrainerRaceHistory> getRaceHistories() {
        return raceHistories;
    }

    public void setRaceHistories(List<TrainerRaceHistory> raceHistories) {
        this.raceHistories = raceHistories != null ? raceHistories : new ArrayList<>();
    }

    // Direct Delegate Getters for convenience
    public String getTrainerId() {
        return profile.getTrainerId();
    }

    public String getTrainerName() {
        return profile.getKanjiName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrainerInfo trainerInfo = (TrainerInfo) o;
        return Objects.equals(profile, trainerInfo.profile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(profile);
    }

    @Override
    public String toString() {
        return "TrainerInfo{" +
                "profile=" + profile +
                ", raceHistoriesCount=" + raceHistories.size() +
                '}';
    }
}
