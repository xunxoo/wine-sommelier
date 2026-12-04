package com.team1.wine.repository;

import com.team1.wine.dto.DeleteLogRow;
import com.team1.wine.dto.WineGrapeInfo;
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

public class JdbcAdminRepository implements AdminRepository {
    private final DataSource dataSource;

    public JdbcAdminRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // 주품종과 같은 품종이 하나라도 있으면 TRG_보조품종_중복방지(ORA-20001) -> 전체 rollback
    @Override
    public int insertSubGrapes(Long wineId, List<Integer> grapeIds) {
        String sql = "INSERT INTO 와인_보조품종 (와인ID, 품종ID) VALUES (?, ?)";
        Connection con = null;
        PreparedStatement pstmt = null;
        try {
            con = getConnection();
            con.setAutoCommit(false);
            pstmt = con.prepareStatement(sql);
            for (int i = 0; i < grapeIds.size(); i++) {
                pstmt.setLong(1, wineId);
                pstmt.setInt(2, grapeIds.get(i));
                pstmt.addBatch();
            }
            int[] cnt = pstmt.executeBatch();
            con.commit();
            return grapeIds.size();
        } catch (SQLException e) {
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException re) {
                re.printStackTrace();
            }
            throw new UncategorizedSQLException("보조품종 일괄 등록", sql, e);
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                }
            } catch (SQLException ae) {
                ae.printStackTrace();
            }
            close(con, pstmt, null);
        }
    }

    @Override
    public Optional<WineGrapeInfo> findWineGrapes(Long wineId) {
        String sql = "SELECT w.와인ID, w.이름, p.품종명 AS 주품종, " +
                "(SELECT LISTAGG(p2.품종명, ', ') WITHIN GROUP (ORDER BY p2.품종명) " +
                "FROM 와인_보조품종 b, 품종 p2 " +
                "WHERE b.품종ID = p2.품종ID " +
                "AND b.와인ID = w.와인ID) AS 보조품종 " +
                "FROM 와인 w, 품종 p " +
                "WHERE w.주품종ID = p.품종ID " +
                "AND w.와인ID = ? ";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, wineId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new WineGrapeInfo(
                        Db.longOrNull(rs, "와인ID"), rs.getString("이름"),
                        rs.getString("주품종"), rs.getString("보조품종")));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new UncategorizedSQLException("와인 품종 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    @Override
    public List<DeleteLogRow> findDeleteLogs() {
        String sql = "SELECT 시음노트ID, 회원ID, 와인ID, 별점, 작성일시, 삭제일시, 삭제자 " +
                "FROM (SELECT 시음노트ID, 회원ID, 와인ID, 별점, 작성일시, 삭제일시, 삭제자 " +
                "FROM 시음노트_삭제이력 " +
                "ORDER BY 삭제일시 DESC) " +
                "WHERE ROWNUM <= 100 ";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            List<DeleteLogRow> logs = new ArrayList<>();
            while (rs.next()) {
                logs.add(new DeleteLogRow(
                        Db.longOrNull(rs, "시음노트ID"),
                        rs.getString("회원ID"),
                        Db.longOrNull(rs, "와인ID"),
                        Db.intOrNull(rs, "별점"),
                        Db.timeOrNull(rs, "작성일시"),
                        Db.timeOrNull(rs, "삭제일시"),
                        rs.getString("삭제자")));
            }
            return logs;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("삭제이력 조회", sql, e);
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
            DataSourceUtils.releaseConnection(conn, dataSource);
        }
    }
}
