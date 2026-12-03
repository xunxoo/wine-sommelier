package com.team1.wine.repository;

import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

// 커넥션은 DataSourceUtils로 얻고 반납 (Spring 트랜잭션과 같은 커넥션 사용)
public class JdbcProcedureRepository implements ProcedureRepository {
    private final DataSource dataSource;

    public JdbcProcedureRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // aromaIds: 향ID를 쉼표로 연결한 문자열 (예: "14,15")
    @Override
    public Long registerNote(String memberId, Long wineId, int sweetness, int acidity, int body,
                             int tannin, int rating, String comment, String aromaIds) {
        String sql = "{call SP_시음노트_등록(?,?,?,?,?,?,?,?,?,?)}";
        Connection conn = null;
        CallableStatement cstmt = null;
        try {
            conn = getConnection();
            cstmt = conn.prepareCall(sql);
            cstmt.setString(1, memberId);
            cstmt.setLong(2, wineId);
            cstmt.setInt(3, sweetness);
            cstmt.setInt(4, acidity);
            cstmt.setInt(5, body);
            cstmt.setInt(6, tannin);
            cstmt.setInt(7, rating);
            cstmt.setString(8, comment);
            cstmt.setString(9, aromaIds);
            cstmt.registerOutParameter(10, Types.NUMERIC);
            cstmt.execute();
            return cstmt.getLong(10);
        } catch (SQLException e) {
            throw new UncategorizedSQLException("SP_시음노트_등록", sql, e);
        } finally {
            close(conn, cstmt);
        }
    }

    @Override
    public int recommend(String memberId, int count) {
        String sql = "{call SP_회원_와인추천(?,?,?)}";
        Connection conn = null;
        CallableStatement cstmt = null;
        try {
            conn = getConnection();
            cstmt = conn.prepareCall(sql);
            cstmt.setString(1, memberId);
            cstmt.setInt(2, count);
            cstmt.registerOutParameter(3, Types.NUMERIC);
            cstmt.execute();
            return cstmt.getInt(3);
        } catch (SQLException e) {
            throw new UncategorizedSQLException("SP_회원_와인추천", sql, e);
        } finally {
            close(conn, cstmt);
        }
    }

    // wineId가 null이면 전체 와인 재계산
    @Override
    public int recalcStats(Long wineId) {
        String sql = "{call SP_와인통계_재계산(?,?)}";
        Connection conn = null;
        CallableStatement cstmt = null;
        try {
            conn = getConnection();
            cstmt = conn.prepareCall(sql);
            if (wineId == null) {
                cstmt.setNull(1, Types.NUMERIC);
            } else {
                cstmt.setLong(1, wineId);
            }
            cstmt.registerOutParameter(2, Types.NUMERIC);
            cstmt.execute();
            return cstmt.getInt(2);
        } catch (SQLException e) {
            throw new UncategorizedSQLException("SP_와인통계_재계산", sql, e);
        } finally {
            close(conn, cstmt);
        }
    }

    private Connection getConnection() {
        return DataSourceUtils.getConnection(dataSource);
    }

    private void close(Connection conn, CallableStatement cstmt) {
        try {
            if (cstmt != null) {
                cstmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (conn != null) {
            DataSourceUtils.releaseConnection(conn, dataSource);
        }
    }
}
