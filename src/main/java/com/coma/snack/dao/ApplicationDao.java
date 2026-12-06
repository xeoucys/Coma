package com.coma.snack.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.coma.snack.dto.admin.SummaryDto;
import com.coma.snack.dto.apply.ApplicationDto;
import com.coma.snack.dto.apply.ApplyRequest;

//application 테이블 접근 (담당: 변연경)

@Repository
public class ApplicationDao {

    private static final String SELECT_APPLICATION =
            "SELECT a.application_id, a.event_id, a.option_id, o.name AS option_name, "
          + "a.student_id, a.name, a.phone, a.pickup_date, a.applied_at, a.paid "
          + "FROM application a "
          + "JOIN event_option o ON a.option_id = o.option_id AND a.event_id = o.event_id ";

    private static final RowMapper<ApplicationDto> APPLICATION_MAPPER =
            new BeanPropertyRowMapper<>(ApplicationDto.class);
    
    private static final RowMapper<SummaryDto> SUMMARY_MAPPER =
            new BeanPropertyRowMapper<>(SummaryDto.class);
    
    private final JdbcTemplate jdbcTemplate;

    public ApplicationDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer insert(Integer eventId, ApplyRequest req) {
        String sql = "INSERT INTO application "
                + "(event_id, option_id, student_id, name, phone, pickup_date) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, eventId);
            ps.setObject(2, req.getOptionId());
            ps.setString(3, req.getStudentId());
            ps.setString(4, req.getName());
            ps.setString(5, req.getPhone());
            ps.setDate(6, Date.valueOf(req.getPickupDate()));
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public boolean exists(Integer eventId, String studentId) {
        String sql = "SELECT COUNT(*) FROM application WHERE event_id = ? AND student_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, eventId, studentId);
        return count != null && count > 0;
    }

    public List<ApplicationDto> findByStudent(String studentId, String name) {
        return jdbcTemplate.query(
                SELECT_APPLICATION + "WHERE a.student_id = ? AND a.name = ? "
                        + "ORDER BY a.applied_at DESC, a.application_id DESC",
                APPLICATION_MAPPER, studentId, name);
    }
    
    // 행사의 신청자 명단 (관리자 화면, CSV). 신청 시각 순
    public List<ApplicationDto> findByEvent(Integer eventId) {
        return jdbcTemplate.query(
                SELECT_APPLICATION + "WHERE a.event_id = ? "
                        + "ORDER BY a.applied_at, a.application_id",
                APPLICATION_MAPPER, eventId);
    }
    
    // 옵션별 신청 수 (관리자 집계, CSV). 신청이 없는 옵션도 0으로 나오게 LEFT JOIN
    public List<SummaryDto> countByOption(Integer eventId) {
        String sql = "SELECT o.option_id, o.name AS option_name, COUNT(a.application_id) AS count "
                + "FROM event_option o "
                + "LEFT JOIN application a ON a.option_id = o.option_id AND a.event_id = o.event_id "
                + "WHERE o.event_id = ? "
                + "GROUP BY o.option_id, o.name "
                + "ORDER BY o.option_id";
        return jdbcTemplate.query(sql, SUMMARY_MAPPER, eventId);
    }
    
    public int updatePaid(Integer applicationId, boolean paid) {
        String sql = "UPDATE application SET paid = ? WHERE application_id = ?";
        return jdbcTemplate.update(sql, paid, applicationId);
    }
}