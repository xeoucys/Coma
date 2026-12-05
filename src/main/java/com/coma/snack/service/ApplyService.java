package com.coma.snack.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.coma.snack.dao.ApplicationDao;
import com.coma.snack.dao.EventDao;
import com.coma.snack.dao.MemberDao;
import com.coma.snack.dao.OptionDao;
import com.coma.snack.dto.ApplicationDto;
import com.coma.snack.dto.ApplyRequest;
import com.coma.snack.dto.ApplyResponse;
import com.coma.snack.dto.EventDto;
import com.coma.snack.dto.EventStatus;
import com.coma.snack.dto.OptionDto;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;

@Service
public class ApplyService {

    private final EventDao eventDao;
    private final OptionDao optionDao;
    private final ApplicationDao applicationDao;
    private final MemberDao memberDao;
    private final EventService eventService;
    
    public ApplyService(EventDao eventDao, OptionDao optionDao, ApplicationDao applicationDao, MemberDao memberDao, EventService eventService) {
    	this.eventDao = eventDao;
    	this.optionDao = optionDao;
    	this.applicationDao = applicationDao;
    	this.memberDao = memberDao;
    	this.eventService = eventService;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApplyResponse apply(Integer eventId, ApplyRequest req) {
        // 1. 행사가 있는지
        EventDto event = eventDao.findById(eventId);
        if (event == null) {
            throw new ApplyException(ErrorCode.EVENT_NOT_FOUND);
        }

        // 2. 옵션이 있는지, 이 행사의 옵션이 맞는지
        OptionDto option = optionDao.findById(req.getOptionId());
        if (option == null || !option.getEventId().equals(eventId)) {
            throw new ApplyException(ErrorCode.OPTION_NOT_FOUND);
        }

        // 3. 신청 기간인지
        EventStatus status = eventService.getStatus(event, LocalDateTime.now());
        if (status == EventStatus.UPCOMING) {
            throw new ApplyException(ErrorCode.NOT_OPEN);
        }
        if (status == EventStatus.CLOSED) {
            throw new ApplyException(ErrorCode.CLOSED);
        }
        
        // 4. 학생회비 납부자인지
        if(!memberDao.exists(req.getStudentId())) {
        	throw new ApplyException(ErrorCode.NOT_MEMBER);
        }
        if(!memberDao.exists(req.getStudentId(), req.getName())) {
        	throw new ApplyException(ErrorCode.INVALID_STUDENT);
        }

        // 5. 이미 신청한 학생인지
        if (applicationDao.exists(eventId, req.getStudentId())) {
            throw new ApplyException(ErrorCode.DUPLICATE);
        }

        // 6. 정원 차감: 남은 수량이 있을 때만 1 줄어듦
        int updated = optionDao.decreaseRemaining(req.getOptionId());
        if (updated == 0) {
            throw new ApplyException(ErrorCode.SOLD_OUT);
        }

        // 7. 저장
        Integer applicationId;
        try {
            applicationId = applicationDao.insert(eventId, req);
        } catch (DuplicateKeyException e) {
            // UNIQUE(student_id, event_id) 위반
            throw new ApplyException(ErrorCode.DUPLICATE);
        } catch (DataIntegrityViolationException e) {
            // 외래키 위반 -- 행사에 없는 수령일, member에 없는 학번
            throw new ApplyException(ErrorCode.INVALID_INPUT);
        }
        
        // 옵션 품절 시 행사 마감
        boolean eventClosed = false;
        if(optionDao.countAvailable(eventId) == 0) {
        	eventDao.markClosed(eventId);
        	eventClosed = true;
        }

        // 8. 성공 응답
        ApplyResponse response = new ApplyResponse();
        response.setSuccess(true);
        response.setCode("SUCCESS");
        response.setMessage("신청이 완료되었습니다.");
        response.setApplicationId(applicationId);
        response.setOptionId(option.getOptionId());
        OptionDto after = optionDao.findById(req.getOptionId());
        response.setRemaining(after.getRemaining());
        response.setEventClosed(eventClosed);
        return response;
    }
    
    public List<ApplicationDto> getMyApplications(String studentId, String name) {
    	return applicationDao.findByStudent(studentId, name);
    }
}