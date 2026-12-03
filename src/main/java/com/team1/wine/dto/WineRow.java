package com.team1.wine.dto;

import java.math.BigDecimal;

public class WineRow {

    private final Long wineId;
    private final String name;
    private final Integer vintage;
    private final String country;
    private final String grape;
    private final Integer price;
    private final Integer points;
    private final String wineType;
    private final Integer noteCount;
    private final BigDecimal avgRating;

    public WineRow(Long wineId, String name, Integer vintage, String country, String grape,
                   Integer price, Integer points, String wineType,
                   Integer noteCount, BigDecimal avgRating) {
        this.wineId = wineId;
        this.name = name;
        this.vintage = vintage;
        this.country = country;
        this.grape = grape;
        this.price = price;
        this.points = points;
        this.wineType = wineType;
        this.noteCount = noteCount;
        this.avgRating = avgRating;
    }

    public Long getWineId() {
        return wineId;
    }

    public String getName() {
        return name;
    }

    public Integer getVintage() {
        return vintage;
    }

    public String getCountry() {
        return country;
    }

    public String getGrape() {
        return grape;
    }

    public Integer getPrice() {
        return price;
    }

    public Integer getPoints() {
        return points;
    }

    public String getWineType() {
        return wineType;
    }

    public Integer getNoteCount() {
        return noteCount;
    }

    public BigDecimal getAvgRating() {
        return avgRating;
    }
}
