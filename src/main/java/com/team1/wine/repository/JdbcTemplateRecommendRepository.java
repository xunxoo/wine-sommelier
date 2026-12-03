package com.team1.wine.repository;

import com.team1.wine.dto.Profile;
import com.team1.wine.dto.RecommendRow;
import com.team1.wine.dto.RecommendStatus;
import com.team1.wine.util.Db;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;

public class JdbcTemplateRecommendRepository implements RecommendRepository {

    private final JdbcTemplate jdbc;

    public JdbcTemplateRecommendRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // 별점 4점 이상 시음노트의 평균
    @Override
    public Profile findProfile(String memberId) {
        String sql = "SELECT ROUND(AVG(당도), 2) AS 당도, ROUND(AVG(산미), 2) AS 산미, " +
                "ROUND(AVG(바디감), 2) AS 바디감, ROUND(AVG(탄닌), 2) AS 탄닌, " +
                "COUNT(*) AS 기준건수 " +
                "FROM 시음노트 " +
                "WHERE 회원ID = ? " +
                "AND 별점 >= 4 ";
        return jdbc.queryForObject(sql, (rs, i) -> new Profile(
                rs.getBigDecimal("당도"), rs.getBigDecimal("산미"),
                rs.getBigDecimal("바디감"), rs.getBigDecimal("탄닌"),
                Db.intOrNull(rs, "기준건수")
        ), memberId);
    }

    @Override
    public List<RecommendRow> findResults(String memberId) {
        String sql = "SELECT r.순위, w.와인ID, w.이름, w.와인종류, w.가격, w.외부평점, ROUND(r.차이점수, 2) AS 차이점수, r.추천일시 " +
                "FROM 추천결과 r, 와인 w " +
                "WHERE r.와인ID = w.와인ID " +
                "AND r.회원ID = ? " +
                "ORDER BY r.순위 ";
        return jdbc.query(sql, (rs, i) -> new RecommendRow(
                Db.intOrNull(rs, "순위"),
                Db.longOrNull(rs, "와인ID"),
                rs.getString("이름"),
                rs.getString("와인종류"),
                Db.intOrNull(rs, "가격"),
                Db.intOrNull(rs, "외부평점"),
                rs.getBigDecimal("차이점수"),
                Db.timeOrNull(rs, "추천일시")
        ), memberId);
    }

    // 남은추천수, 추천갱신필요는 시음노트 작성 시 트리거 06 -> 07 -> 08이 갱신
    @Override
    public RecommendStatus findStatus(String memberId) {
        String sql = "SELECT m.남은추천수, m.추천갱신필요, " +
                "(SELECT COUNT(*) FROM 추천결과 r WHERE r.회원ID = m.회원ID) AS 추천결과수 " +
                "FROM 회원 m " +
                "WHERE m.회원ID = ? ";
        return jdbc.queryForObject(sql, (rs, i) -> new RecommendStatus(
                Db.intOrNull(rs, "남은추천수"),
                rs.getString("추천갱신필요"),
                Db.intOrNull(rs, "추천결과수")
        ), memberId);
    }
}
