package com.team1.wine.dto;

import java.math.BigDecimal;
import java.util.List;

public class SearchReport {

    private final String groupLabel;
    private final List<GroupSubtotal> subtotals;
    private final int totalCount;
    private final BigDecimal avgPrice;
    private final BigDecimal avgPoints;
    private final WineRow topPointsWine;

    public SearchReport(String groupLabel, List<GroupSubtotal> subtotals, int totalCount,
                        BigDecimal avgPrice, BigDecimal avgPoints, WineRow topPointsWine) {
        this.groupLabel = groupLabel;
        this.subtotals = subtotals;
        this.totalCount = totalCount;
        this.avgPrice = avgPrice;
        this.avgPoints = avgPoints;
        this.topPointsWine = topPointsWine;
    }

    public String getGroupLabel() {
        return groupLabel;
    }

    public List<GroupSubtotal> getSubtotals() {
        return subtotals;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public BigDecimal getAvgPoints() {
        return avgPoints;
    }

    public WineRow getTopPointsWine() {
        return topPointsWine;
    }
}
