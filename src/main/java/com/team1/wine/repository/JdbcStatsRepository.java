package com.team1.wine.repository;

import com.team1.wine.dto.GrapeCount;
import com.team1.wine.dto.GroupGrapeStat;
import com.team1.wine.dto.PriceBandStat;
import com.team1.wine.util.Db;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcStatsRepository implements StatsRepository {
    private final DataSource dataSource;

    public JdbcStatsRepository(DataSource dataSource) {
        this.dataSource = dataSource;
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
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            List<PriceBandStat> stats = new ArrayList<>();
            while (rs.next()) {
                stats.add(new PriceBandStat(
                        Db.intOrNull(rs, "가격대"), rs.getBigDecimal("평균만족도"), Db.intOrNull(rs, "시음횟수")));
            }
            return stats;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("가격대별 통계 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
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
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            pstmt.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            pstmt.setInt(3, topN);
            rs = pstmt.executeQuery();
            List<GrapeCount> grapes = new ArrayList<>();
            while (rs.next()) {
                grapes.add(new GrapeCount(rs.getString("품종명"), Db.intOrNull(rs, "시음횟수")));
            }
            return grapes;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("인기 품종 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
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
        Connection conn = null;
        try {
            conn = getConnection();
            List<GroupGrapeStat> result = new ArrayList<>();
            for (String ageGroup : findGroups(conn, groupSql)) {
                result.addAll(findTop3(conn, topSql, ageGroup, ageGroup));
            }
            return result;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("연령대별 선호 품종 조회", topSql, e);
        } finally {
            close(conn, null, null);
        }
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
        Connection conn = null;
        try {
            conn = getConnection();
            List<GroupGrapeStat> result = new ArrayList<>();
            for (String gender : findGroups(conn, groupSql)) {
                // 성별은 NULL 허용 -> NULL 그룹은 = ? 대신 IS NULL로 조회
                if (gender == null) {
                    result.addAll(findTop3(conn, topSql.formatted("h.성별 IS NULL"), null, null));
                } else {
                    result.addAll(findTop3(conn, topSql.formatted("h.성별 = ?"), gender, gender));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("성별 선호 품종 조회", topSql, e);
        } finally {
            close(conn, null, null);
        }
    }

    private List<String> findGroups(Connection conn, String sql) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            List<String> groups = new ArrayList<>();
            while (rs.next()) {
                groups.add(rs.getString(1));
            }
            return groups;
        } finally {
            close(null, pstmt, rs);
        }
    }

    // param이 null이면 바인딩 안 함 (IS NULL 조회용)
    private List<GroupGrapeStat> findTop3(Connection conn, String sql, String groupName, String param)
            throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement(sql);
            if (param != null) {
                pstmt.setString(1, param);
            }
            rs = pstmt.executeQuery();
            List<GroupGrapeStat> stats = new ArrayList<>();
            while (rs.next()) {
                stats.add(new GroupGrapeStat(groupName, rs.getString("품종명"),
                        rs.getBigDecimal("평균평점"), Db.intOrNull(rs, "시음횟수")));
            }
            return stats;
        } finally {
            close(null, pstmt, rs);
        }
    }

    private Connection getConnection() {
        return DataSourceUtils.getConnection(dataSource);
    }

    private void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (pstmt != null) {
                pstmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (conn != null) {
            DataSourceUtils.releaseConnection(conn, dataSource);
        }
    }
}
