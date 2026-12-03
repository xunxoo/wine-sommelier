package com.team1.wine.repository;

import com.team1.wine.dto.Profile;
import com.team1.wine.dto.RecommendRow;
import com.team1.wine.dto.RecommendStatus;

import java.util.List;

public interface RecommendRepository {

    Profile findProfile(String memberId);

    List<RecommendRow> findResults(String memberId);

    RecommendStatus findStatus(String memberId);
}
