package com.coma.snack.dao;

import java.util.ArrayList;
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

    // 학번이 납부자 명단에 있는지 확인
    public boolean exists(String studentId) {
        String sql = "SELECT COUNT(*) FROM member WHERE student_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, studentId);
        return count != null && count > 0;
    }

    // 학번과 이름이 모두 일치하는 납부자가 있는지 확인
    public boolean exists(String studentId, String name) {
        String sql = "SELECT COUNT(*) FROM member WHERE student_id = ? AND name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, studentId, name);
        return count != null && count > 0;
    }

    // 명단 여러 명 저장 (학번 -> 이름). 이미 있는 학번은 건너뛰고, 새로 추가된 인원 수를 반환
    public int insertAll(Map<String, String> members) {
        if (members == null || members.isEmpty()) {
            return 0;
        }
        int before = countAll();
        String sql = "INSERT IGNORE INTO member (student_id, name) VALUES (?, ?)";
        jdbcTemplate.batchUpdate(sql, new ArrayList<>(members.entrySet()), 100, (ps, e) -> {
            ps.setString(1, e.getKey());
            ps.setString(2, e.getValue());
        });
        return countAll() - before;
    }

    private int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM member", Integer.class);
        return count == null ? 0 : count;
    }
}