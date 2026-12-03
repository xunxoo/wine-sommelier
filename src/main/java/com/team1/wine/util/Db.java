package com.team1.wine.util;

import org.springframework.dao.DataAccessException;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public final class Db {

    private Db() {
    }

    public static Integer intOrNull(ResultSet rs, String column) throws SQLException {
        BigDecimal v = rs.getBigDecimal(column);
        return v == null ? null : v.intValue();
    }

    public static Long longOrNull(ResultSet rs, String column) throws SQLException {
        BigDecimal v = rs.getBigDecimal(column);
        return v == null ? null : v.longValue();
    }

    public static LocalDateTime timeOrNull(ResultSet rs, String column) throws SQLException {
        Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toLocalDateTime();
    }

    // 빈 문자열이면 null
    public static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    // RAISE_APPLICATION_ERROR(-20010, ...)이면 20010, SQL 오류가 없으면 0
    public static int oracleErrorCode(Throwable e) {
        Throwable t = e;
        while (t != null) {
            if (t instanceof java.sql.SQLException) {
                java.sql.SQLException se = (java.sql.SQLException) t;
                return se.getErrorCode();
            }
            if (t.getCause() == t) {
                break;
            }
            t = t.getCause();
        }
        return 0;
    }

    // "ORA-20001: 메시지\nORA-06512: ..."에서 메시지만 추출
    public static String userMessage(Throwable e) {
        // JPA 커밋 오류처럼 여러 겹 감싸인 경우가 있어 가장 안쪽 SQL 오류 탐색
        Throwable cause = e;
        if (e instanceof DataAccessException
                && ((DataAccessException) e).getMostSpecificCause() != null) {
            cause = ((DataAccessException) e).getMostSpecificCause();
        }
        Throwable t = e;
        while (t != null) {
            if (t instanceof java.sql.SQLException) {
                cause = t;
            }
            if (t.getCause() == t) {
                break;
            }
            t = t.getCause();
        }
        String msg = cause.getMessage();
        if (msg == null) {
            return "처리 중 오류가 발생했습니다.";
        }
        String firstLine = msg.split("\\R")[0];
        if (firstLine.matches("^ORA-20\\d{3}: .*")) {
            return firstLine.substring(firstLine.indexOf(':') + 1).trim();
        }
        if (firstLine.startsWith("ORA-06550") || firstLine.startsWith("ORA-00904")
                || firstLine.startsWith("ORA-00942") || firstLine.startsWith("ORA-02289")) {
            return "DB에 필요한 프로시저·테이블·시퀀스가 아직 없습니다. (" + firstLine + ")";
        }
        return firstLine;
    }
}
