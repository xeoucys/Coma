/**
 * event 테이블 접근 (담당: 변연경)
 *
 * TODO (JdbcTemplate 사용)
 * - findAll(): List<EventDto>
 * - findById(Integer eventId): EventDto
 * - findPickupDates(Integer eventId): List<LocalDate>
 */
package com.coma.snack.dao;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.coma.snack.dto.EventDto;

@Repository
public class EventDao {

    private static final String SELECT_EVENT =
            "SELECT event_id, name, open_at, close_at, closed FROM event ";

    private static final RowMapper<EventDto> EVENT_MAPPER =
            new BeanPropertyRowMapper<>(EventDto.class);

    private final JdbcTemplate jdbcTemplate;

    public EventDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<EventDto> findAll() {
        return jdbcTemplate.query(SELECT_EVENT + "ORDER BY open_at DESC", EVENT_MAPPER);
    }
    
    public EventDto findById(Integer eventId) {
    	List<EventDto> list = jdbcTemplate.query(
                SELECT_EVENT + "WHERE event_id = ?", EVENT_MAPPER, eventId);
    	return list.isEmpty() ? null : list.get(0);
    }
    
    public List<LocalDate> findPickupDates(Integer eventId) {
        return jdbcTemplate.query(
                "SELECT pickup_date FROM event_pickup_date "
                        + "WHERE event_id = ? ORDER BY pickup_date",
                (rs, rowNum) -> rs.getDate("pickup_date").toLocalDate(),
                eventId);
    }
    
    public int markClosed(Integer eventId) {
        String sql = "UPDATE event SET closed = TRUE WHERE event_id = ? AND closed = FALSE";
        return jdbcTemplate.update(sql, eventId);
    }
    
    public List<EventDto> findExpiredOpenEvents(LocalDateTime now) {
        return jdbcTemplate.query(
                SELECT_EVENT + "WHERE closed = FALSE AND close_at <= ? ORDER BY close_at",
                EVENT_MAPPER, Timestamp.valueOf(now));
    }
}
