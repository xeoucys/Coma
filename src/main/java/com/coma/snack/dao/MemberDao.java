package com.coma.snack.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

    public boolean existsByStudentIdAndName(String studentId, String name) {
        String sql = "SELECT COUNT(*) FROM member WHERE student_id = ? AND name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, studentId, name);
        return count != null && count > 0;
    }

    // CSV 업로드용: 명단에 추가하고, 이미 있는 학번이면 이름만 갱신 (기존 행은 지우지 않음)
    public int saveAll(Map<String, String> members) {
        String sql = "INSERT INTO member (student_id, name) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE name = VALUES(name)";
        List<Map.Entry<String, String>> rows = new ArrayList<>(members.entrySet());
        jdbcTemplate.batchUpdate(sql, rows, 100, (ps, row) -> {
            ps.setString(1, row.getKey());
            ps.setString(2, row.getValue());
        });
        return rows.size();
    }
}