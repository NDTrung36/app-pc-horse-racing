package com.trung.crawler.horse;

import java.util.ArrayList;
import java.util.List;

public class HorseNode {
    private HorseProfileNode profileNode = new HorseProfileNode();
    private HorsePedigreeNode pedigreeNode = new HorsePedigreeNode();
    private List<HorseRaceHistoryNode> raceHistoryNodes = new ArrayList<>();

    public HorseNode() {
    }

    public HorseProfileNode getProfileNode() {
        return profileNode;
    }

    public void setProfileNode(HorseProfileNode profileNode) {
        this.profileNode = profileNode != null ? profileNode : new HorseProfileNode();
    }

    public HorsePedigreeNode getPedigreeNode() {
        return pedigreeNode;
    }

    public void setPedigreeNode(HorsePedigreeNode pedigreeNode) {
        this.pedigreeNode = pedigreeNode != null ? pedigreeNode : new HorsePedigreeNode();
    }

    public List<HorseRaceHistoryNode> getRaceHistoryNodes() {
        return raceHistoryNodes;
    }

    public void setRaceHistoryNodes(List<HorseRaceHistoryNode> raceHistoryNodes) {
        this.raceHistoryNodes = raceHistoryNodes != null ? raceHistoryNodes : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "HorseNode{" +
                "profileNode=" + profileNode +
                ", pedigreeNode=" + pedigreeNode +
                ", raceHistoryCount=" + raceHistoryNodes.size() +
                '}';
    }
}
