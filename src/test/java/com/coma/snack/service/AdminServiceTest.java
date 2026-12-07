package com.coma.snack.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import com.coma.snack.dao.EventDao;
import com.coma.snack.dto.admin.AdminSignupRequest;
import com.coma.snack.dto.apply.ApplicationDto;
import com.coma.snack.dto.apply.ApplyRequest;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;

@SpringBootTest
class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private ApplyService applyService;

    @Autowired
    private EventService eventService;

    @Autowired
    private EventDao eventDao;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // application-local.properties의 가입 코드
    @Value("${admin.signup-code}")
    private String signupCode;

    private static final Integer EVENT_ID = 1;
    private static final Integer OPTION_ID = 1;
    private static final String STUDENT_ID = "9900100";
    private static final String TEST_EVENT_NAME = "JUnit 삭제 테스트 행사";

    // 테스트마다 실행 전: 행사 1을 신청 기간으로, 수량 채우기, 테스트 학생 등록
    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM application WHERE student_id LIKE '99%'");
        jdbcTemplate.update("UPDATE event SET open_at = '2026-01-01 00:00:00', "
                + "close_at = '2099-12-31 23:59:59', closed = false WHERE event_id = ?", EVENT_ID);
        jdbcTemplate.update("UPDATE event_option SET remaining = capacity WHERE event_id = ?", EVENT_ID);
        jdbcTemplate.update("INSERT IGNORE INTO member (student_id, name) VALUES (?, ?)", STUDENT_ID, "테스트");
    }

    // 테스트마다 실행 후: 테스트로 만든 관리자, 신청, 학생, 행사 지우기
    @AfterEach
    void tearDown() {
        jdbcTemplate.update("DELETE FROM admin WHERE login_id LIKE 'test_%'");
        jdbcTemplate.update("DELETE FROM application WHERE student_id LIKE '99%'");
        jdbcTemplate.update("DELETE FROM member WHERE student_id LIKE '99%'");
        jdbcTemplate.update("DELETE FROM event WHERE name = ?", TEST_EVENT_NAME);
    }

    private AdminSignupRequest signupRequest(String loginId, String password, String code) {
        AdminSignupRequest req = new AdminSignupRequest();
        req.setLoginId(loginId);
        req.setPassword(password);
        req.setSignupCode(code);
        return req;
    }

    // 테스트 학생으로 신청 1건을 만들고 신청 번호를 돌려준다
    private Integer applyOnce(Integer eventId, Integer optionId, LocalDate pickupDate) {
        ApplyRequest req = new ApplyRequest();
        req.setStudentId(STUDENT_ID);
        req.setName("테스트");
        req.setPhone("010-0000-0000");
        req.setOptionId(optionId);
        req.setPickupDate(pickupDate);
        return applyService.apply(eventId, req).getApplicationId();
    }

    @Test
    void 회원가입_후_로그인_성공() {
        adminService.signup(signupRequest("test_admin", "pw1234", signupCode));

        assertTrue(adminService.login("test_admin", "pw1234"));
    }

    @Test
    void 비밀번호가_틀리거나_없는_아이디면_로그인_실패() {
        adminService.signup(signupRequest("test_admin", "pw1234", signupCode));

        assertFalse(adminService.login("test_admin", "wrong"));
        assertFalse(adminService.login("test_nobody", "pw1234"));
    }

    @Test
    void 같은_아이디로_가입하면_DUPLICATE_LOGIN_ID() {
        adminService.signup(signupRequest("test_admin", "pw1234", signupCode));

        ApplyException e = assertThrows(ApplyException.class,
                () -> adminService.signup(signupRequest("test_admin", "other", signupCode)));
        assertEquals(ErrorCode.DUPLICATE_LOGIN_ID, e.getErrorCode());
    }

    @Test
    void 가입_코드가_틀리면_INVALID_INPUT() {
        ApplyException e = assertThrows(ApplyException.class,
                () -> adminService.signup(signupRequest("test_admin", "pw1234", "wrong-code")));
        assertEquals(ErrorCode.INVALID_INPUT, e.getErrorCode());
        assertFalse(adminService.login("test_admin", "pw1234"));   // 가입되지 않았어야 함
    }

    @Test
    void 비밀번호는_해시로_저장() {
        adminService.signup(signupRequest("test_admin", "pw1234", signupCode));

        String hash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM admin WHERE login_id = ?", String.class, "test_admin");
        assertEquals(64, hash.length());   // SHA-256 = 16진수 64자리
        assertNotEquals("pw1234", hash);   // 원래 비밀번호가 그대로 저장되면 안 됨
    }
    
    // 명단에서 신청 번호로 1건 찾기
    private ApplicationDto findApplication(List<ApplicationDto> list, Integer applicationId) {
        for (ApplicationDto application : list) {
            if (application.getApplicationId().equals(applicationId)) {
                return application;
            }
        }
        return null;
    }

    @Test
    void 입금_여부를_바꾸면_명단에_반영() {
        LocalDate pickupDate = eventDao.findPickupDates(EVENT_ID).get(0);
        Integer applicationId = applyOnce(EVENT_ID, OPTION_ID, pickupDate);

        adminService.updatePaid(applicationId, true);
        assertTrue(findApplication(adminService.getApplications(EVENT_ID), applicationId).isPaid());

        adminService.updatePaid(applicationId, false);
        assertFalse(findApplication(adminService.getApplications(EVENT_ID), applicationId).isPaid());
    }

    @Test
    void 없는_신청의_입금_여부를_바꾸면_INVALID_INPUT() {
        ApplyException e = assertThrows(ApplyException.class,
                () -> adminService.updatePaid(999999, true));
        assertEquals(ErrorCode.INVALID_INPUT, e.getErrorCode());
    }

    @Test
    void CSV에_명단과_집계가_들어감() {
        LocalDate pickupDate = eventDao.findPickupDates(EVENT_ID).get(0);
        applyOnce(EVENT_ID, OPTION_ID, pickupDate);

        String csv = adminService.toCsv(EVENT_ID);

        assertTrue(csv.startsWith("학번,이름,전화번호,옵션,수령일,신청 시각,간식 수령 여부"));
        assertTrue(csv.contains(STUDENT_ID + ",테스트,010-0000-0000,"));
        assertTrue(csv.contains("옵션,신청 수"));
    }
    
    @Test
    void 진행_중인_행사를_삭제하면_신청_내역도_삭제() {
        // 삭제용 행사 만들기 (진행 중) → 옵션 1개, 수령일 1개, 신청 1건
        jdbcTemplate.update("INSERT INTO event (name, open_at, close_at, closed) "
                + "VALUES (?, '2026-01-01 00:00:00', '2099-12-31 23:59:59', false)", TEST_EVENT_NAME);
        Integer eventId = jdbcTemplate.queryForObject("SELECT MAX(event_id) FROM event", Integer.class);

        jdbcTemplate.update("INSERT INTO event_option (event_id, name, capacity, remaining) "
                + "VALUES (?, '삭제 테스트 옵션', 5, 5)", eventId);
        Integer optionId = jdbcTemplate.queryForObject("SELECT MAX(option_id) FROM event_option", Integer.class);

        LocalDate pickupDate = LocalDate.of(2026, 12, 31);
        jdbcTemplate.update("INSERT INTO event_pickup_date (event_id, pickup_date) VALUES (?, ?)", eventId, pickupDate);

        applyOnce(eventId, optionId, pickupDate);

        eventService.deleteEvent(eventId);

        assertEquals(0, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM event WHERE event_id = ?", Integer.class, eventId));
        assertEquals(0, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM event_option WHERE event_id = ?", Integer.class, eventId));
        assertEquals(0, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM application WHERE event_id = ?", Integer.class, eventId));
    }

    @Test
    void 없는_행사를_삭제하면_EVENT_NOT_FOUND() {
        ApplyException e = assertThrows(ApplyException.class,
                () -> eventService.deleteEvent(999999));
        assertEquals(ErrorCode.EVENT_NOT_FOUND, e.getErrorCode());
    }
}