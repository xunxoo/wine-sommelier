package com.team1.wine.dto;

import java.math.BigDecimal;

// 평균은 값이 있는 와인만으로 계산, 없으면 null
public class GroupSubtotal {

    private final String groupName;
    private final int count;
    private final BigDecimal avgPrice;
    private final BigDecimal avgPoints;
    private final BigDecimal avgRating;
    private final WineRow topPointsWine;

    public GroupSubtotal(String groupName, int count, BigDecimal avgPrice,
                         BigDecimal avgPoints, BigDecimal avgRating, WineRow topPointsWine) {
        this.groupName = groupName;
        this.count = count;
        this.avgPrice = avgPrice;
        this.avgPoints = avgPoints;
        this.avgRating = avgRating;
        this.topPointsWine = topPointsWine;
    }

    public String getGroupName() {
        return groupName;
    }

    public int getCount() {
        return count;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public BigDecimal getAvgPoints() {
        return avgPoints;
    }

    public BigDecimal getAvgRating() {
        return avgRating;
    }

    public WineRow getTopPointsWine() {
        return topPointsWine;
    }
}
