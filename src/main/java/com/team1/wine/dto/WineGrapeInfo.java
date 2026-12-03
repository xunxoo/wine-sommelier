package com.team1.wine.dto;

// 보조품종 등록 전 확인용
public class WineGrapeInfo {

    private final Long wineId;
    private final String name;
    private final String mainGrape;
    private final String subGrapes;

    public WineGrapeInfo(Long wineId, String name, String mainGrape, String subGrapes) {
        this.wineId = wineId;
        this.name = name;
        this.mainGrape = mainGrape;
        this.subGrapes = subGrapes;
    }

    public Long getWineId() {
        return wineId;
    }

    public String getName() {
        return name;
    }

    public String getMainGrape() {
        return mainGrape;
    }

    public String getSubGrapes() {
        return subGrapes;
    }
}
