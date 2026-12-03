package com.team1.wine.repository;

import com.team1.wine.dto.GrapeCount;
import com.team1.wine.dto.GroupGrapeStat;
import com.team1.wine.dto.PriceBandStat;
import com.team1.wine.util.Db;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplateStatsRepository implements StatsRepository {

    private final JdbcTemplate jdbc;

    public JdbcTemplateStatsRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public List<PriceBandStat> priceBand() {
        String sql = "SELECT TRUNC(w.가격, -1) AS 가격대, " +
                "ROUND(AVG(s.별점), 2) AS 평균만족도, " +
                "COUNT(*) AS 시음횟수 " +
                "FROM 와인 w, 시음노트 s " +
                "WHERE w.와인ID = s.와인ID " +
                "AND w.가격 IS NOT NULL " +
                "GROUP BY TRUNC(w.가격, -1) " +
                "ORDER BY 가격대 ASC ";
        return jdbc.query(sql, (rs, i) -> new PriceBandStat(
                Db.intOrNull(rs, "가격대"), rs.getBigDecimal("평균만족도"), Db.intOrNull(rs, "시음횟수")));
    }

    @Override
    public List<GrapeCount> topGrapes(LocalDate from, LocalDate to, int topN) {
        String sql = "SELECT 품종명, 시음횟수 " +
                "FROM (SELECT p.품종명, COUNT(s.시음노트ID) AS 시음횟수 " +
                "FROM 시음노트 s, 와인 w, 품종 p " +
                "WHERE s.와인ID   = w.와인ID " +
                "AND w.주품종ID = p.품종ID " +
                "AND s.작성일시 >= ? " +
                "AND s.작성일시 <  ? " +
                "GROUP BY p.품종명 " +
                "ORDER BY 시음횟수 DESC) " +
                "WHERE ROWNUM <= ? ";
        return jdbc.query(sql, (rs, i) -> new GrapeCount(rs.getString("품종명"), Db.intOrNull(rs, "시음횟수")),
                Timestamp.valueOf(from.atStartOfDay()),
                Timestamp.valueOf(to.plusDays(1).atStartOfDay()),
                topN);
    }

    // 연령대마다 ROWNUM <= 3으로 상위 3개를 따로 조회해 합침
    @Override
    public List<GroupGrapeStat> byAgeGroup() {
        String groupSql = "SELECT DISTINCT TRUNC(EXTRACT(YEAR FROM SYSDATE) - EXTRACT(YEAR FROM h.생년월일), -1) || '대' AS 연령대 " +
                "FROM 회원 h, 시음노트 s, 와인 w, 품종 p " +
                "WHERE h.회원ID = s.회원ID " +
                "AND s.와인ID = w.와인ID " +
                "AND w.주품종ID = p.품종ID " +
                "ORDER BY 연령대 ";
        String topSql = "SELECT 품종명, 평균평점, 시음횟수 " +
                "FROM (SELECT p.품종명, " +
                "ROUND(AVG(s.별점), 2) AS 평균평점, " +
                "COUNT(*) AS 시음횟수 " +
                "FROM 회원 h, 시음노트 s, 와인 w, 품종 p " +
                "WHERE h.회원ID = s.회원ID " +
                "AND s.와인ID = w.와인ID " +
                "AND w.주품종ID = p.품종ID " +
                "AND TRUNC(EXTRACT(YEAR FROM SYSDATE) - EXTRACT(YEAR FROM h.생년월일), -1) || '대' = ? " +
                "GROUP BY p.품종명 " +
                "ORDER BY COUNT(*) DESC, AVG(s.별점) DESC) " +
                "WHERE ROWNUM <= 3 ";
        List<GroupGrapeStat> result = new ArrayList<>();
        for (String ageGroup : jdbc.queryForList(groupSql, String.class)) {
            result.addAll(jdbc.query(topSql, (rs, i) -> new GroupGrapeStat(ageGroup, rs.getString("품종명"),
                    rs.getBigDecimal("평균평점"), Db.intOrNull(rs, "시음횟수")), ageGroup));
        }
        return result;
    }

    // 성별마다 ROWNUM <= 3으로 상위 3개를 따로 조회해 합침
    @Override
    public List<GroupGrapeStat> byGender() {
        String groupSql = "SELECT DISTINCT h.성별 " +
                "FROM 회원 h, 시음노트 s, 와인 w, 품종 p " +
                "WHERE h.회원ID = s.회원ID " +
                "AND s.와인ID = w.와인ID " +
                "AND w.주품종ID = p.품종ID " +
                "ORDER BY h.성별 ";
        String topSql = "SELECT 품종명, 평균평점, 시음횟수 " +
                "FROM (SELECT p.품종명, " +
                "ROUND(AVG(s.별점), 2) AS 평균평점, " +
                "COUNT(*) AS 시음횟수 " +
                "FROM 회원 h, 시음노트 s, 와인 w, 품종 p " +
                "WHERE h.회원ID = s.회원ID " +
                "AND s.와인ID = w.와인ID " +
                "AND w.주품종ID = p.품종ID " +
                "AND %s " +
                "GROUP BY p.품종명 " +
                "ORDER BY COUNT(*) DESC, AVG(s.별점) DESC) " +
                "WHERE ROWNUM <= 3 ";
        List<GroupGrapeStat> result = new ArrayList<>();
        for (String gender : jdbc.queryForList(groupSql, String.class)) {
            // 성별은 NULL 허용 -> NULL 그룹은 = ? 대신 IS NULL로 조회
            RowMapper<GroupGrapeStat> mapper = (rs, i) -> new GroupGrapeStat(gender, rs.getString("품종명"),
                    rs.getBigDecimal("평균평점"), Db.intOrNull(rs, "시음횟수"));
            if (gender == null) {
                result.addAll(jdbc.query(topSql.formatted("h.성별 IS NULL"), mapper));
            } else {
                result.addAll(jdbc.query(topSql.formatted("h.성별 = ?"), mapper, gender));
            }
        }
        return result;
    }
}
