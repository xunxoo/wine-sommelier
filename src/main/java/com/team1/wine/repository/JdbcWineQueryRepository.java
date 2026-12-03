package com.team1.wine.repository;

import com.team1.wine.dto.Grape;
import com.team1.wine.dto.NoteRow;
import com.team1.wine.dto.WineNames;
import com.team1.wine.dto.WineRow;
import com.team1.wine.dto.WineSearchCond;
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
import java.util.Map;
import java.util.Optional;

public class JdbcWineQueryRepository implements WineQueryRepository {

    // 사용자 입력을 SQL에 그대로 붙이지 않도록 정렬은 화이트리스트로만 받음
    private static final Map<String, String> SORTS = Map.of(
            "points", "w.외부평점 DESC NULLS LAST",
            "rating", "w.평균별점 DESC NULLS LAST, w.시음노트수 DESC",
            "priceAsc", "w.가격 ASC NULLS LAST",
            "priceDesc", "w.가격 DESC NULLS LAST",
            "vintage", "w.빈티지 DESC NULLS LAST"
    );

    private final DataSource dataSource;

    public JdbcWineQueryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<WineRow> search(WineSearchCond c) {
        List<Object> args = new ArrayList<>();
        // 정렬 결과를 인라인뷰로 감싸야 ROWNUM으로 상위 200건 자르기 가능
        String sql = "SELECT 와인ID, 이름, 빈티지, 국가, 품종명, 가격, 외부평점, 와인종류, 시음노트수, 평균별점\n"
                + "  FROM (\n" + buildQuery(c, args) + "\n)\n WHERE ROWNUM <= 200";
        return queryWines(sql, args, "와인 검색");
    }

    @Override
    public List<WineRow> searchAll(WineSearchCond c) {
        List<Object> args = new ArrayList<>();
        return queryWines(buildQuery(c, args), args, "와인 보고서 조회");
    }

    // 입력하지 않은 조건은 빼고, ?에 바인딩할 값은 args에 순서대로 담음
    private String buildQuery(WineSearchCond c, List<Object> args) {
        StringBuilder sql = new StringBuilder("SELECT w.와인ID, w.이름, w.빈티지, 지.국가, p.품종명, " +
                "w.가격, w.외부평점, w.와인종류, w.시음노트수, w.평균별점 " +
                "FROM 와인 w, 양조장 y, 지역 지, 품종 p " +
                "WHERE w.양조장ID = y.양조장ID " +
                "AND y.지역ID   = 지.지역ID " +
                "AND w.주품종ID = p.품종ID ");

        String keyword = Db.blankToNull(c.getKeyword());
        if (keyword != null) {
            sql.append("   AND (UPPER(w.이름) LIKE ? OR UPPER(y.양조장명) LIKE ?)\n");
            String like = "%" + keyword.toUpperCase() + "%";
            args.add(like);
            args.add(like);
        }
        if (Db.blankToNull(c.getWineType()) != null) {
            sql.append("   AND w.와인종류 = ?\n");
            args.add(c.getWineType());
        }
        if (Db.blankToNull(c.getCountry()) != null) {
            sql.append("   AND 지.국가 = ?\n");
            args.add(c.getCountry());
        }
        if (c.getGrapeId() != null) {
            sql.append("   AND w.주품종ID = ?\n");
            args.add(c.getGrapeId());
        }
        if (c.getMinPrice() != null) {
            sql.append("   AND w.가격 >= ?\n");
            args.add(c.getMinPrice());
        }
        if (c.getMaxPrice() != null) {
            sql.append("   AND w.가격 <= ?\n");
            args.add(c.getMaxPrice());
        }
        if (c.getMinVintage() != null) {
            sql.append("   AND w.빈티지 >= ?\n");
            args.add(c.getMinVintage());
        }
        if (c.getMaxVintage() != null) {
            sql.append("   AND w.빈티지 <= ?\n");
            args.add(c.getMaxVintage());
        }
        sql.append(" ORDER BY ").append(SORTS.getOrDefault(c.getSort(), SORTS.get("points")));
        return sql.toString();
    }

    private List<WineRow> queryWines(String sql, List<Object> args, String task) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            for (int i = 0; i < args.size(); i++) {
                pstmt.setObject(i + 1, args.get(i));
            }
            rs = pstmt.executeQuery();
            List<WineRow> wines = new ArrayList<>();
            while (rs.next()) {
                wines.add(new WineRow(
                        Db.longOrNull(rs, "와인ID"),
                        rs.getString("이름"),
                        Db.intOrNull(rs, "빈티지"),
                        rs.getString("국가"),
                        rs.getString("품종명"),
                        Db.intOrNull(rs, "가격"),
                        Db.intOrNull(rs, "외부평점"),
                        rs.getString("와인종류"),
                        Db.intOrNull(rs, "시음노트수"),
                        rs.getBigDecimal("평균별점")));
            }
            return wines;
        } catch (SQLException e) {
            throw new UncategorizedSQLException(task, sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    // 기본 정보는 JPA로 조회, 조인이 필요한 이름만 여기서 조회
    @Override
    public Optional<WineNames> findNames(Long wineId) {
        String sql = "SELECT y.양조장명, 지.국가, 지.주도, 지.세부지역, p.품종명 AS 주품종, " +
                "(SELECT LISTAGG(p2.품종명, ', ') WITHIN GROUP (ORDER BY p2.품종명) " +
                "FROM 와인_보조품종 b, 품종 p2 " +
                "WHERE b.품종ID = p2.품종ID " +
                "AND b.와인ID = w.와인ID) AS 보조품종 " +
                "FROM 와인 w, 양조장 y, 지역 지, 품종 p " +
                "WHERE w.양조장ID = y.양조장ID " +
                "AND y.지역ID   = 지.지역ID " +
                "AND w.주품종ID = p.품종ID " +
                "AND w.와인ID   = ? ";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, wineId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new WineNames(
                        rs.getString("양조장명"),
                        rs.getString("국가"),
                        rs.getString("주도"),
                        rs.getString("세부지역"),
                        rs.getString("주품종"),
                        rs.getString("보조품종")));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new UncategorizedSQLException("와인 상세 이름 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    @Override
    public List<NoteRow> findNotesOfWine(Long wineId) {
        String sql = "SELECT s.시음노트ID, s.회원ID, h.이름 AS 회원이름, s.와인ID, s.작성일시, " +
                "s.당도, s.산미, s.바디감, s.탄닌, s.별점, s.한줄평, " +
                "(SELECT LISTAGG(a.향이름, ', ') WITHIN GROUP (ORDER BY a.향이름) " +
                "FROM 시음노트_향 sa, 향 a " +
                "WHERE sa.향ID = a.향ID " +
                "AND sa.시음노트ID = s.시음노트ID) AS 향목록 " +
                "FROM 시음노트 s, 회원 h " +
                "WHERE s.회원ID = h.회원ID " +
                "AND s.와인ID = ? " +
                "ORDER BY s.작성일시 DESC ";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, wineId);
            rs = pstmt.executeQuery();
            List<NoteRow> notes = new ArrayList<>();
            while (rs.next()) {
                notes.add(new NoteRow(
                        Db.longOrNull(rs, "시음노트ID"),
                        rs.getString("회원ID"),
                        rs.getString("회원이름"),
                        Db.longOrNull(rs, "와인ID"),
                        null,
                        Db.timeOrNull(rs, "작성일시"),
                        Db.intOrNull(rs, "당도"),
                        Db.intOrNull(rs, "산미"),
                        Db.intOrNull(rs, "바디감"),
                        Db.intOrNull(rs, "탄닌"),
                        Db.intOrNull(rs, "별점"),
                        rs.getString("한줄평"),
                        rs.getString("향목록")));
            }
            return notes;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("와인 시음노트 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    @Override
    public List<String> findCountries() {
        String sql = "SELECT DISTINCT 국가 FROM 지역 ORDER BY 국가";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            List<String> countries = new ArrayList<>();
            while (rs.next()) {
                countries.add(rs.getString(1));
            }
            return countries;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("국가 목록 조회", sql, e);
        } finally {
            close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Grape> findGrapes() {
        String sql = "SELECT 품종ID, 품종명 FROM 품종 ORDER BY 품종명";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            List<Grape> grapes = new ArrayList<>();
            while (rs.next()) {
                grapes.add(new Grape(Db.longOrNull(rs, "품종ID"), rs.getString("품종명")));
            }
            return grapes;
        } catch (SQLException e) {
            throw new UncategorizedSQLException("품종 목록 조회", sql, e);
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
