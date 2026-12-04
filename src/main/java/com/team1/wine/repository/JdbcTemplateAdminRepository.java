package com.team1.wine.repository;

import com.team1.wine.dto.DeleteLogRow;
import com.team1.wine.dto.WineGrapeInfo;
import com.team1.wine.util.Db;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class JdbcTemplateAdminRepository implements AdminRepository {

    private final JdbcTemplate jdbc;

    public JdbcTemplateAdminRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // 주품종과 같은 품종이 하나라도 있으면 TRG_보조품종_중복방지(ORA-20001) -> 전체 rollback
    @Override
    @Transactional
    public int insertSubGrapes(Long wineId, List<Integer> grapeIds) {
        String sql = "INSERT INTO 와인_보조품종 (와인ID, 품종ID) VALUES (?, ?)";
        for (int i = 0; i < grapeIds.size(); i++) {
            jdbc.update(sql, wineId, grapeIds.get(i));
        }
        return grapeIds.size();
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
        return jdbc.query(sql, (rs, i) -> new WineGrapeInfo(
                Db.longOrNull(rs, "와인ID"), rs.getString("이름"),
                rs.getString("주품종"), rs.getString("보조품종")
        ), wineId).stream().findFirst();
    }

    @Override
    public List<DeleteLogRow> findDeleteLogs() {
        String sql = "SELECT 시음노트ID, 회원ID, 와인ID, 별점, 작성일시, 삭제일시, 삭제자 " +
                "FROM (SELECT 시음노트ID, 회원ID, 와인ID, 별점, 작성일시, 삭제일시, 삭제자 " +
                "FROM 시음노트_삭제이력 " +
                "ORDER BY 삭제일시 DESC) " +
                "WHERE ROWNUM <= 100 ";
        return jdbc.query(sql, (rs, i) -> new DeleteLogRow(
                Db.longOrNull(rs, "시음노트ID"),
                rs.getString("회원ID"),
                Db.longOrNull(rs, "와인ID"),
                Db.intOrNull(rs, "별점"),
                Db.timeOrNull(rs, "작성일시"),
                Db.timeOrNull(rs, "삭제일시"),
                rs.getString("삭제자")
        ));
    }
}
