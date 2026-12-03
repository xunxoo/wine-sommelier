package com.team1.wine.repository;

import com.team1.wine.dto.Aroma;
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

public class JdbcAromaRepository implements AromaRepository {
    private final DataSource dataSource;

    public JdbcAromaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Aroma> findAll() {
        String sql = "SELECT 향ID, 향이름, 향미분류 FROM 향 ORDER BY 향미분류, 향이름";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            List<Aroma> aromas = new ArrayList<>();
            while (rs.next()) {
                aromas.add(new Aroma(Db.longOrNull(rs, "향ID"), rs.getString("향이름"), rs.getString("향미분류")));
            }
            return aromas;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("향 목록 조회", sql, e);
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
