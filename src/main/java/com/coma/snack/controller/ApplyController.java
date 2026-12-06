package com.coma.snack.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coma.snack.dto.ApplyResponse;
import com.coma.snack.dto.admin.MemberDto;
import com.coma.snack.dto.apply.ApplicationDto;
import com.coma.snack.dto.apply.ApplyRequest;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;
import com.coma.snack.service.ApplyService;
import com.coma.snack.websocket.StockNotifier;

@RestController
@RequestMapping("/api")
public class ApplyController {

    private final ApplyService applyService;
    private final StockNotifier stockNotifier;
    
    public ApplyController(ApplyService applyService, StockNotifier stockNotifier) {
    	this.applyService = applyService;
    	this.stockNotifier = stockNotifier;
    }

    // 전화번호 형식: 010-0000-0000
    private static final String PHONE_PATTERN = "010-?\\d{4}-?\\d{4}";
    
    // 간식 신청 (event.html)
    @PostMapping("/events/{eventId}/applications")
    public ApplyResponse apply(@PathVariable("eventId") Integer eventId,
                               @RequestBody ApplyRequest req) {
    	// 입력값 검사: 빈 값이나 형식이 틀린 값이면 INVALID_INPUT
        if (req.getStudentId() == null || !req.getStudentId().matches(MemberDto.STUDENT_ID_PATTERN)) {
            throw new ApplyException(ErrorCode.INVALID_INPUT);
        }
        if (req.getName() == null || req.getName().isBlank()) {
            throw new ApplyException(ErrorCode.INVALID_INPUT);
        }
        if (req.getPhone() == null || !req.getPhone().matches(PHONE_PATTERN)) {
            throw new ApplyException(ErrorCode.INVALID_INPUT);
        }
        if (req.getOptionId() == null || req.getPickupDate() == null) {
            throw new ApplyException(ErrorCode.INVALID_INPUT);
        }
        ApplyResponse response = applyService.apply(eventId, req);

        // 신청이 commit된 뒤에 남은 수량 알림
        stockNotifier.notifyStock(eventId, response.getOptionId(), response.getRemaining());
        if(response.isEventClosed()) {
        	stockNotifier.notifyClosed(eventId);
        }
        return response;
    }
    
    // 명단 확인
    @GetMapping("/applications")
    public List<ApplicationDto> getMyApplications(@RequestParam("studentId") String studentId, @RequestParam("name") String name) {
    	if(!studentId.matches(MemberDto.STUDENT_ID_PATTERN)) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    	if(name.isBlank()) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    	return applyService.getMyApplications(studentId, name);
    }
}