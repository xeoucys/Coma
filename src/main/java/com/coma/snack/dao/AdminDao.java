package com.coma.snack.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.coma.snack.dto.admin.AdminDto;

/**
 * admin(관리자 계정) 테이블 접근 (담당: 변연경)
 */
@Repository
public class AdminDao {

    private static final RowMapper<AdminDto> ADMIN_MAPPER =
            new BeanPropertyRowMapper<>(AdminDto.class);

    private final JdbcTemplate jdbcTemplate;

    public AdminDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 아이디로 관리자 계정 조회 (로그인용). 없으면 null
    public AdminDto findByLoginId(String loginId) {
        List<AdminDto> list = jdbcTemplate.query(
                "SELECT admin_id, login_id, password_hash FROM admin WHERE login_id = ?",
                ADMIN_MAPPER, loginId);
        return list.isEmpty() ? null : list.get(0);
    }

    // 이미 사용 중인 아이디인지 확인 (회원가입용)
    public boolean existsByLoginId(String loginId) {
        String sql = "SELECT COUNT(*) FROM admin WHERE login_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, loginId);
        return count != null && count > 0;
    }

    // 관리자 계정 저장 (비밀번호는 해시한 값을 받음). 새 관리자 번호 반환
    public Integer insert(String loginId, String passwordHash) {
        String sql = "INSERT INTO admin (login_id, password_hash) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, loginId);
            ps.setString(2, passwordHash);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }
}