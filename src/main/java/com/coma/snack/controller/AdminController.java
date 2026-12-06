package com.coma.snack.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coma.snack.config.AdminInterceptor;
import com.coma.snack.dto.AdminLoginRequest;
import com.coma.snack.dto.AdminSignupRequest;
import com.coma.snack.dto.ApplicationDto;
import com.coma.snack.dto.ApplyResponse;
import com.coma.snack.dto.EventDetailDto;
import com.coma.snack.dto.MemberDto;
import com.coma.snack.dto.PaidRequest;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;
import com.coma.snack.service.AdminService;
import com.coma.snack.service.EventService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
	
	private final AdminService adminService;
    private final EventService eventService;
    
    public AdminController(AdminService adminService, EventService eventService) {
    	this.adminService = adminService;
    	this.eventService = eventService;
    }

    // 납부자 명단 등록 (members.html)
    @PostMapping("/members")
    public ApplyResponse registerMembers(@RequestBody List<MemberDto> members) {
        if (members == null || members.isEmpty()) {
            throw new ApplyException(ErrorCode.INVALID_INPUT);
        }
        for (MemberDto member : members) {
            if (member.getStudentId() == null || !member.getStudentId().matches(MemberDto.STUDENT_ID_PATTERN)) {
                throw new ApplyException(ErrorCode.INVALID_INPUT);
            }
            if (member.getName() == null || member.getName().isBlank()) {
                throw new ApplyException(ErrorCode.INVALID_INPUT);
            }
        }
        adminService.registerMembers(members);
        return success("학생회비 납부자가 등록되었습니다.");
    }
    
    // 관리자 회원가입
    @PostMapping("/signup")
    public ApplyResponse signup(@RequestBody AdminSignupRequest req) {
    	// 입력값 검사
    	if (req.getLoginId() == null || req.getLoginId().isBlank() || req.getLoginId().length() > 30) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    	if(req.getPassword() == null || req.getPassword().isBlank()) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    	
    	adminService.signup(req);
    	return success("회원가입이 완료되었습니다.");
    }
    
    // 관리자 로그인
    @PostMapping("/login")
    public ApplyResponse login(@RequestBody AdminLoginRequest req, HttpSession session) {
    	if (req.getLoginId() == null || req.getPassword() == null) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    	if (!adminService.login(req.getLoginId(), req.getPassword())) {
    		throw new ApplyException(ErrorCode.ADMIN_AUTH_FAILED);
    	}
    	
    	session.setAttribute(AdminInterceptor.ADMIN_SESSION, true);
    	return success("로그인되었습니다.");
    }
    
    // 관리자 로그아웃
    @PostMapping("/logout")
    public ApplyResponse logout(HttpSession session) {
    	session.invalidate();
    	return success("로그아웃되었습니다.");
    }
    
    // 성공 응답
    private ApplyResponse success(String message) {
    	ApplyResponse response = new ApplyResponse();
    	response.setSuccess(true);
    	response.setCode("SUCCESS");
    	response.setMessage(message);
    	return response;
    }
    
    // 신청자 명단 (applicants.html)
    @GetMapping("/events/{eventId}/applications")
    public List<ApplicationDto> getApplications(@PathVariable("eventId") Integer eventId) {
    	eventService.getEventDetail(eventId);
    	return adminService.getApplications(eventId);
    }
    
    
    // CSV 다운로드 (applications.html)
    @GetMapping("/events/{eventId}/applications.csv")
    public ResponseEntity<byte[]> downloadCsv(@PathVariable("eventId") Integer eventId) {
    	//  행사 조회
    	EventDetailDto event = eventService.getEventDetail(eventId);
    	// 파일 이름 (년도)_(간식 행사 이름).csv -- 년도: 행사 시작일 기준
    	String fileName = event.getOpenAt().getYear() + "_" + event.getName() + ".csv";
    	
    	byte[] body = ("\uFEFF" + adminService.toCsv(eventId)).getBytes(StandardCharsets.UTF_8); // BOM -> UTF-8
    	
    	HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.add(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName, StandardCharsets.UTF_8).build().toString());
        return new ResponseEntity<>(body, headers, HttpStatus.OK);
    }
    
    @PatchMapping("/applications/{applicationId}/paid")
    public ApplyResponse updatePaid(@PathVariable("applicationId") Integer applicationId, @RequestBody PaidRequest req) {
    	if(req.getPaid() == null) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    	adminService.updatePaid(applicationId, req.getPaid());
    	return success("입금 여부가 변경되었습니다.");
    }
    
    @DeleteMapping("/events/{eventId}")
    public ApplyResponse deleteEvent(@PathVariable("eventId") Integer eventId) {
    	eventService.deleteEvent(eventId);
    	return success("행사가 삭제되었습니다.");
    }
}