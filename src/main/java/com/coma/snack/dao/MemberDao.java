package com.coma.snack.dao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.coma.snack.dto.MemberDto;

/**
 * member(납부자 명단) 테이블 접근 (담당: 변연경)
 * 명단은 관리자(admin_id)마다 따로 관리한다.
 */
@Repository
public class MemberDao {

    private final JdbcTemplate jdbcTemplate;

    public MemberDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 학번이 이 관리자의 납부자 명단에 있는지 확인
    public boolean exists(Integer adminId, String studentId) {
        String sql = "SELECT COUNT(*) FROM member WHERE admin_id = ? AND student_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, adminId, studentId);
        return count != null && count > 0;
    }

    // 학번과 이름이 모두 일치하는 납부자가 이 관리자의 명단에 있는지 확인
    public boolean exists(Integer adminId, String studentId, String name) {
        String sql = "SELECT COUNT(*) FROM member WHERE admin_id = ? AND student_id = ? AND name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, adminId, studentId, name);
        return count != null && count > 0;
    }

    // 이 관리자의 명단에 여러 명 저장. 이미 있는 학번은 건너뜀
    public void insertAll(Integer adminId, List<MemberDto> members) {
        if (members == null || members.isEmpty()) {
            return;
        }
        String sql = "INSERT IGNORE INTO member (admin_id, student_id, name) VALUES (?, ?, ?)";
        jdbcTemplate.batchUpdate(sql, members, 100, (ps, m) -> {
            ps.setInt(1, adminId);
            ps.setString(2, m.getStudentId());
            ps.setString(3, m.getName());
        });
    }
}}