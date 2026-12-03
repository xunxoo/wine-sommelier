package com.team1.wine.repository;

import com.team1.wine.domain.Member;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class JdbcTemplateMemberRepository implements MemberRepository {

    private final JdbcTemplate jdbc;

    public JdbcTemplateMemberRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Optional<Member> findById(String memberId) {
        String sql = "SELECT 회원ID, 비밀번호, 이름, 생년월일, 성별, 회원가입일자, 권한 FROM 회원 WHERE 회원ID = ?";
        List<Member> result = jdbc.query(sql, memberRowMapper(), memberId);
        return result.stream().findAny();
    }

    private RowMapper<Member> memberRowMapper() {
        return (rs, rowNum) -> new Member(
                rs.getString("회원ID"),
                rs.getString("비밀번호"),
                rs.getString("이름"),
                toLocalDate(rs.getDate("생년월일")),
                rs.getString("성별"),
                toLocalDate(rs.getDate("회원가입일자")),
                rs.getString("권한")
        );
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }
}
