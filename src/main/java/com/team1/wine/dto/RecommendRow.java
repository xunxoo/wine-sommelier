package com.team1.wine.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RecommendRow {

    private final Integer rank;
    private final Long wineId;
    private final String name;
    private final String wineType;
    private final Integer price;
    private final Integer points;
    private final BigDecimal diffScore;
    private final LocalDateTime recommendedAt;

    public RecommendRow(Integer rank, Long wineId, String name, String wineType, Integer price,
                        Integer points, BigDecimal diffScore, LocalDateTime recommendedAt) {
        this.rank = rank;
        this.wineId = wineId;
        this.name = name;
        this.wineType = wineType;
        this.price = price;
        this.points = points;
        this.diffScore = diffScore;
        this.recommendedAt = recommendedAt;
    }

    public Integer getRank() {
        return rank;
    }

    public Long getWineId() {
        return wineId;
    }

    public String getName() {
        return name;
    }

    public String getWineType() {
        return wineType;
    }

    public Integer getPrice() {
        return price;
    }

    public Integer getPoints() {
        return points;
    }

    public BigDecimal getDiffScore() {
        return diffScore;
    }

    public LocalDateTime getRecommendedAt() {
        return recommendedAt;
    }
}
