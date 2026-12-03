package com.team1.wine.repository;

import com.team1.wine.domain.TastingNote;
import com.team1.wine.util.Db;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// 등록은 SP_시음노트_등록, 시음노트_향 삭제는 TRG_시음노트_삭제처리 담당
public class JdbcTastingNoteRepository implements TastingNoteRepository {
    private static final String COLUMNS = "시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평";

    private final DataSource dataSource;

    public JdbcTastingNoteRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<TastingNote> findById(Long noteId) {
        String sql = "SELECT " + COLUMNS + " FROM 시음노트 WHERE 시음노트ID = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, noteId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(toNote(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new UncategorizedSQLException("시음노트 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    @Override
    public List<TastingNote> findByMemberId(String memberId) {
        String sql = "SELECT " + COLUMNS + " FROM 시음노트 WHERE 회원ID = ? ORDER BY 작성일시 DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, memberId);
            rs = pstmt.executeQuery();
            List<TastingNote> notes = new ArrayList<>();
            while (rs.next()) {
                notes.add(toNote(rs));
            }
            return notes;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("내 시음노트 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    // 회원ID, 와인ID는 SET에서 제외 (트리거 변경 금지 검사 대상)
    @Override
    public void update(TastingNote note) {
        String sql = "UPDATE 시음노트 SET 당도 = ?, 산미 = ?, 바디감 = ?, 탄닌 = ?, 별점 = ?, 한줄평 = ? WHERE 시음노트ID = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            setIntOrNull(pstmt, 1, note.getSweetness());
            setIntOrNull(pstmt, 2, note.getAcidity());
            setIntOrNull(pstmt, 3, note.getBody());
            setIntOrNull(pstmt, 4, note.getTannin());
            setIntOrNull(pstmt, 5, note.getRating());
            pstmt.setString(6, note.getComment());
            pstmt.setLong(7, note.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new UncategorizedSQLException("시음노트 수정", sql, e);
        } finally {
            close(conn, pstmt, null);
        }
    }

    @Override
    public void delete(TastingNote note) {
        String sql = "DELETE FROM 시음노트 WHERE 시음노트ID = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, note.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new UncategorizedSQLException("시음노트 삭제", sql, e);
        } finally {
            close(conn, pstmt, null);
        }
    }

    private static TastingNote toNote(ResultSet rs) throws SQLException {
        return new TastingNote(
                Db.longOrNull(rs, "시음노트ID"),
                rs.getString("회원ID"),
                Db.longOrNull(rs, "와인ID"),
                Db.timeOrNull(rs, "작성일시"),
                Db.intOrNull(rs, "당도"),
                Db.intOrNull(rs, "산미"),
                Db.intOrNull(rs, "바디감"),
                Db.intOrNull(rs, "탄닌"),
                Db.intOrNull(rs, "별점"),
                rs.getString("한줄평"));
    }

    private static void setIntOrNull(PreparedStatement pstmt, int index, Integer value) throws SQLException {
        if (value == null) {
            pstmt.setNull(index, Types.NUMERIC);
        } else {
            pstmt.setInt(index, value);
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
