package com.team1.wine.repository;

import com.team1.wine.dto.Aroma;
import com.team1.wine.util.Db;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;

public class JdbcTemplateAromaRepository implements AromaRepository {

    private final JdbcTemplate jdbc;

    public JdbcTemplateAromaRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public List<Aroma> findAll() {
        return jdbc.query("SELECT 향ID, 향이름, 향미분류 FROM 향 ORDER BY 향미분류, 향이름",
                (rs, i) -> new Aroma(Db.longOrNull(rs, "향ID"), rs.getString("향이름"), rs.getString("향미분류")));
    }
}
