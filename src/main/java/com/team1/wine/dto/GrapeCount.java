package com.team1.wine.dto;

public class GrapeCount {

    private final String grape;
    private final Integer noteCount;

    public GrapeCount(String grape, Integer noteCount) {
        this.grape = grape;
        this.noteCount = noteCount;
    }

    public String getGrape() {
        return grape;
    }

    public Integer getNoteCount() {
        return noteCount;
    }
}
