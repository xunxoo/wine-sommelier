package com.team1.wine.repository;

import com.team1.wine.domain.Wine;
import com.team1.wine.util.Db;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcWineRepository implements WineRepository {
    private static final String COLUMNS = "와인ID, 양조장ID, 주품종ID, 이름, 빈티지, 가격, 외부평점, 와인종류, "
            + "산미, 당도, 바디감, 탄닌, 시음노트수, 별점합계, 평균별점";
    // Oracle IN 목록은 최대 1000개 -> 나눠서 조회
    private static final int IN_LIMIT = 1000;

    private final DataSource dataSource;

    public JdbcWineRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Wine> findById(Long wineId) {
        String sql = "SELECT " + COLUMNS + " FROM 와인 WHERE 와인ID = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, wineId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(toWine(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new UncategorizedSQLException("와인 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Wine> findByIds(List<Long> wineIds) {
        if (wineIds.isEmpty()) {
            return List.of();
        }
        List<Wine> wines = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String sql = null;
        try {
            conn = getConnection();
            for (int from = 0; from < wineIds.size(); from += IN_LIMIT) {
                List<Long> chunk = wineIds.subList(from, Math.min(from + IN_LIMIT, wineIds.size()));
                StringBuilder marks = new StringBuilder();
                for (int i = 0; i < chunk.size(); i++) {
                    marks.append(i == 0 ? "?" : ", ?");
                }
                sql = "SELECT " + COLUMNS + " FROM 와인 WHERE 와인ID IN (" + marks + ")";
                pstmt = conn.prepareStatement(sql);
                for (int i = 0; i < chunk.size(); i++) {
                    pstmt.setLong(i + 1, chunk.get(i));
                }
                rs = pstmt.executeQuery();
                while (rs.next()) {
                    wines.add(toWine(rs));
                }
                close(null, pstmt, rs);
                pstmt = null;
                rs = null;
            }
            return wines;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("와인 목록 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    private static Wine toWine(ResultSet rs) throws SQLException {
        return new Wine(
                Db.longOrNull(rs, "와인ID"),
                Db.longOrNull(rs, "양조장ID"),
                Db.longOrNull(rs, "주품종ID"),
                rs.getString("이름"),
                Db.intOrNull(rs, "빈티지"),
                Db.intOrNull(rs, "가격"),
                Db.intOrNull(rs, "외부평점"),
                rs.getString("와인종류"),
                Db.intOrNull(rs, "산미"),
                Db.intOrNull(rs, "당도"),
                Db.intOrNull(rs, "바디감"),
                Db.intOrNull(rs, "탄닌"),
                Db.intOrNull(rs, "시음노트수"),
                Db.intOrNull(rs, "별점합계"),
                rs.getBigDecimal("평균별점"));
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
