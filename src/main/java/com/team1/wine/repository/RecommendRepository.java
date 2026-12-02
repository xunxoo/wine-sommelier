package com.team1.wine.repository;

import java.util.List;
import java.util.Map;

public interface RecommendRepository {

    List> findRecommendationsByMemberId(Long memberId);

    boolean isRefreshNeeded(Long memberId);

    int findRemainingCount(Long memberId);
}