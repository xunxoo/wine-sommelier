package com.team1.wine.repository;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcProcedureRepository implements ProcedureRepository {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcCall registerNoteCall;
    private final SimpleJdbcCall recalculateStatsCall;
    private final SimpleJdbcCall recommendWineCall;

    public JdbcProcedureRepository(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);

        // 01_SP_시음노트_등록.sql
        this.registerNoteCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("SP_시음노트_등록")
                .declareParameters(
                        new SqlParameter("Pi_회원ID", Types.NUMERIC),
                        new SqlParameter("Pi_와인ID", Types.NUMERIC),
                        new SqlParameter("Pi_당도", Types.NUMERIC),
                        new SqlParameter("Pi_산미", Types.NUMERIC),
                        new SqlParameter("Pi_바디감", Types.NUMERIC),
                        new SqlParameter("Pi_탄닌", Types.NUMERIC),
                        new SqlParameter("Pi_별점", Types.NUMERIC),
                        new SqlParameter("Pi_한줄평", Types.VARCHAR),
                        new SqlParameter("Pi_향목록", Types.VARCHAR),
                        new SqlOutParameter("Po_시음노트ID", Types.NUMERIC)
                );

        // 02_SP_와인통계_재계산.sql
        this.recalculateStatsCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("SP_와인통계_재계산")
                .declareParameters(
                        new SqlParameter("Pi_와인ID", Types.NUMERIC),
                        new SqlOutParameter("Po_갱신수", Types.NUMERIC)
                );

        // 03_SP_회원_와인추천.sql
        this.recommendWineCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("SP_회원_와인추천")
                .declareParameters(
                        new SqlParameter("Pi_회원ID", Types.NUMERIC),
                        new SqlParameter("Pi_추천수", Types.NUMERIC),
                        new SqlOutParameter("Po_추천건수", Types.NUMERIC)
                );
    }

    @Override
    public Long registerTastingNote(
            Long memberId,
            Long wineId,
            Integer sweetness,
            Integer acidity,
            Integer body,
            Integer tannin,
            Double rating,
            String comment,
            String aromaIdsCsv
    ) {
        Map<String, Object> params = new HashMap<>();
        params.put("Pi_회원ID", memberId);
        params.put("Pi_와인ID", wineId);
        params.put("Pi_당도", sweetness);
        params.put("Pi_산미", acidity);
        params.put("Pi_바디감", body);
        params.put("Pi_탄닌", tannin);
        params.put("Pi_별점", rating);
        params.put("Pi_한줄평", comment);
        params.put("Pi_향목록", aromaIdsCsv);

        Map<String, Object> out = registerNoteCall.execute(params);
        Object noteId = out.get("Po_시음노트ID");
        if (noteId instanceof BigDecimal bd) {
            return bd.longValue();
        }
        return noteId != null ? Long.valueOf(noteId.toString()) : null;
    }

    @Override
    public long recalculateWineStats(Long wineId) {
        Map<String, Object> params = new HashMap<>();
        params.put("Pi_와인ID", wineId); // null이면 전체 와인 갱신

        Map<String, Object> out = recalculateStatsCall.execute(params);
        Object updatedCount = out.get("Po_갱신수");
        if (updatedCount instanceof BigDecimal bd) {
            return bd.longValue();
        }
        return updatedCount != null ? Long.parseLong(updatedCount.toString()) : 0L;
    }

    @Override
    public int recommendWinesForMember(Long memberId, int recommendCount) {
        Map<String, Object> params = new HashMap<>();
        params.put("Pi_회원ID", memberId);
        params.put("Pi_추천수", recommendCount);

        Map<String, Object> out = recommendWineCall.execute(params);
        Object count = out.get("Po_추천건수");
        if (count instanceof BigDecimal bd) {
            return bd.intValue();
        }
        return count != null ? Integer.parseInt(count.toString()) : 0;
    }
}