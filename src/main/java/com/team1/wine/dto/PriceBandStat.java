package com.team1.wine.dto;

import java.math.BigDecimal;

public class PriceBandStat {

    private final Integer priceBand;
    private final BigDecimal avgRating;
    private final Integer noteCount;

    public PriceBandStat(Integer priceBand, BigDecimal avgRating, Integer noteCount) {
        this.priceBand = priceBand;
        this.avgRating = avgRating;
        this.noteCount = noteCount;
    }

    public Integer getPriceBand() {
        return priceBand;
    }

    public BigDecimal getAvgRating() {
        return avgRating;
    }

    public Integer getNoteCount() {
        return noteCount;
    }
}
