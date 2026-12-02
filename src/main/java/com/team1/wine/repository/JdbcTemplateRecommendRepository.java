package com.team1.wine.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcTemplateRecommendRepository implements RecommendRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcTemplateRecommendRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List> findRecommendationsByMemberId(Long memberId) {
        String sql = """
                SELECT r.회원ID,
                       r.와인ID,
                       r.순위,
                       r.차이점수,
                       w.와인명,
                       w.당도,
                       w.산미,
                       w.바디감,
                       w.탄닌,
                       w.평균별점,
                       w.외부평점
                  FROM 추천결과 r
                  JOIN 와인 w ON w.와인ID = r.와인ID
                 WHERE r.회원ID = ?
                 ORDER BY r.순위 ASC
                """;
        return jdbcTemplate.queryForList(sql, memberId);
    }

    @Override
    public boolean isRefreshNeeded(Long memberId) {
        String sql = "SELECT 추천갱신필요 FROM 회원 WHERE 회원ID = ?";
        String flag = jdbcTemplate.queryForObject(sql, String.class, memberId);
        return "Y".equalsIgnoreCase(flag);
    }

    @Override
    public int findRemainingCount(Long memberId) {
        String sql = "SELECT NVL(남은추천수, 0) FROM 회원 WHERE 회원ID = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, memberId);
        return count != null ? count : 0;
    }
}