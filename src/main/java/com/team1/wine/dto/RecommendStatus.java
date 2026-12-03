package com.team1.wine.dto;

public class RecommendStatus {

    private final Integer remaining;
    private final String refreshNeeded;
    private final Integer resultCount;

    public RecommendStatus(Integer remaining, String refreshNeeded, Integer resultCount) {
        this.remaining = remaining;
        this.refreshNeeded = refreshNeeded;
        this.resultCount = resultCount;
    }

    public Integer getRemaining() {
        return remaining;
    }

    public String getRefreshNeeded() {
        return refreshNeeded;
    }

    public Integer getResultCount() {
        return resultCount;
    }

    public boolean needsRefresh() {
        return "Y".equals(refreshNeeded) || resultCount == null || resultCount == 0;
    }
}
