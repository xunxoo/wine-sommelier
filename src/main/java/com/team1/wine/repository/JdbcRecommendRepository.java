package com.team1.wine.repository;

import com.team1.wine.dto.Profile;
import com.team1.wine.dto.RecommendRow;
import com.team1.wine.dto.RecommendStatus;
import com.team1.wine.util.Db;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcRecommendRepository implements RecommendRepository {
    private final DataSource dataSource;

    public JdbcRecommendRepository(DataSource dataSource) {
        this.dataSource = dataSource;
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
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, memberId);
            rs = pstmt.executeQuery();
            // JdbcTemplate.queryForObject 처럼 결과가 없으면 EmptyResultDataAccessException
            if (!rs.next()) {
                throw new EmptyResultDataAccessException(1);
            }
            return new Profile(
                    rs.getBigDecimal("당도"), rs.getBigDecimal("산미"),
                    rs.getBigDecimal("바디감"), rs.getBigDecimal("탄닌"),
                    Db.intOrNull(rs, "기준건수"));
        } catch (SQLException e) {
            throw new UncategorizedSQLException("선호 프로파일 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    @Override
    public List<RecommendRow> findResults(String memberId) {
        String sql = "SELECT r.순위, w.와인ID, w.이름, w.와인종류, w.가격, w.외부평점, ROUND(r.차이점수, 2) AS 차이점수, r.추천일시 " +
                "FROM 추천결과 r, 와인 w " +
                "WHERE r.와인ID = w.와인ID " +
                "AND r.회원ID = ? " +
                "ORDER BY r.순위 ";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, memberId);
            rs = pstmt.executeQuery();
            List<RecommendRow> results = new ArrayList<>();
            while (rs.next()) {
                results.add(new RecommendRow(
                        Db.intOrNull(rs, "순위"),
                        Db.longOrNull(rs, "와인ID"),
                        rs.getString("이름"),
                        rs.getString("와인종류"),
                        Db.intOrNull(rs, "가격"),
                        Db.intOrNull(rs, "외부평점"),
                        rs.getBigDecimal("차이점수"),
                        Db.timeOrNull(rs, "추천일시")));
            }
            return results;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("추천결과 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    // 남은추천수, 추천갱신필요는 시음노트 작성 시 트리거 06 -> 07 -> 08이 갱신
    @Override
    public RecommendStatus findStatus(String memberId) {
        String sql = "SELECT m.남은추천수, m.추천갱신필요, " +
                "(SELECT COUNT(*) FROM 추천결과 r WHERE r.회원ID = m.회원ID) AS 추천결과수 " +
                "FROM 회원 m " +
                "WHERE m.회원ID = ? ";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, memberId);
            rs = pstmt.executeQuery();
            if (!rs.next()) {
                throw new EmptyResultDataAccessException(1);
            }
            return new RecommendStatus(
                    Db.intOrNull(rs, "남은추천수"),
                    rs.getString("추천갱신필요"),
                    Db.intOrNull(rs, "추천결과수"));
        } catch (SQLException e) {
            throw new UncategorizedSQLException("추천 상태 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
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
//            DataSourceUtils.releaseConnection(conn, dataSource);
        }
    }
}
