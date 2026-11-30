package com.coma.snack.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * member(납부자 명단) 테이블 접근 (담당: 변연경)
 */
@Repository
public class MemberDao {

    private final JdbcTemplate jdbcTemplate;

    public MemberDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean exists(String studentId) {
        String sql = "SELECT COUNT(*) FROM member WHERE student_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, studentId);
        return count != null && count > 0;
    }

    public boolean exists(String studentId, String name) {
        String sql = "SELECT COUNT(*) FROM member WHERE student_id = ? AND name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, studentId, name);
        return count != null && count > 0;
    }
}