package com.trung.crawler.trainer;

import java.util.ArrayList;
import java.util.List;

public class TrainerNode {
    private TrainerProfileNode profileNode = new TrainerProfileNode();
    private List<TrainerRaceHistoryNode> raceHistoryNodes = new ArrayList<>();

    public TrainerNode() {
    }

    public TrainerProfileNode getProfileNode() {
        return profileNode;
    }

    public void setProfileNode(TrainerProfileNode profileNode) {
        this.profileNode = profileNode != null ? profileNode : new TrainerProfileNode();
    }

    public List<TrainerRaceHistoryNode> getRaceHistoryNodes() {
        return raceHistoryNodes;
    }

    public void setRaceHistoryNodes(List<TrainerRaceHistoryNode> raceHistoryNodes) {
        this.raceHistoryNodes = raceHistoryNodes != null ? raceHistoryNodes : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "TrainerNode{" +
                "profileNode=" + profileNode +
                ", raceHistoryCount=" + raceHistoryNodes.size() +
                '}';
    }
}
