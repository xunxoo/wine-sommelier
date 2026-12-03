package com.team1.wine.dto;

import java.math.BigDecimal;

public class GroupGrapeStat {

    private final String groupName;
    private final String grape;
    private final BigDecimal avgRating;
    private final Integer noteCount;

    public GroupGrapeStat(String groupName, String grape, BigDecimal avgRating, Integer noteCount) {
        this.groupName = groupName;
        this.grape = grape;
        this.avgRating = avgRating;
        this.noteCount = noteCount;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getGrape() {
        return grape;
    }

    public BigDecimal getAvgRating() {
        return avgRating;
    }

    public Integer getNoteCount() {
        return noteCount;
    }
}
