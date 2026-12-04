package com.team1.wine.service;

import com.team1.wine.dto.Profile;
import com.team1.wine.dto.RecommendRow;
import com.team1.wine.dto.RecommendStatus;
import com.team1.wine.repository.ProcedureRepository;
import com.team1.wine.repository.RecommendRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendService {

    // 추천 받기 폼의 기본값과 동일
    public static final int AUTO_RECOMMEND_COUNT = 5;

    private final ProcedureRepository procedureRepository;
    private final RecommendRepository recommendRepository;

    @Autowired
    public RecommendService(ProcedureRepository procedureRepository, RecommendRepository recommendRepository) {
        this.procedureRepository = procedureRepository;
        this.recommendRepository = recommendRepository;
    }

    public int runRecommend(String memberId, int count) {
        return procedureRepository.recommend(memberId, count);
    }

    // 추천갱신필요가 'Y'이거나 추천결과가 없으면 새로 추천
    public boolean refreshIfNeeded(String memberId) {
        RecommendStatus status = recommendRepository.findStatus(memberId);
        if (!status.needsRefresh()) {
            return false;
        }
        procedureRepository.recommend(memberId, AUTO_RECOMMEND_COUNT);
        return true;
    }

    public RecommendStatus status(String memberId) {
        return recommendRepository.findStatus(memberId);
    }

    public Profile profile(String memberId) {
        return recommendRepository.findProfile(memberId);
    }

    public List<RecommendRow> results(String memberId) {
        return recommendRepository.findResults(memberId);
    }
}
