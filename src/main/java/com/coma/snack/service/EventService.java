package com.coma.snack.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.coma.snack.dao.EventDao;
import com.coma.snack.dao.OptionDao;
import com.coma.snack.dto.event.EventDetailDto;
import com.coma.snack.dto.event.EventDto;
import com.coma.snack.dto.event.EventStatus;
import com.coma.snack.dto.event.EventSummaryDto;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;


@Service
public class EventService {

    private final EventDao eventDao;
    private final OptionDao optionDao;
    
    public EventService(EventDao eventDao, OptionDao optionDao) {
    	this.eventDao = eventDao;
    	this.optionDao = optionDao;
    }

    // GET /api/events
    public List<EventSummaryDto> getEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<EventSummaryDto> result = new ArrayList<>();

        for (EventDto event : eventDao.findAll()) {
            EventSummaryDto summary = new EventSummaryDto();
            summary.setEventId(event.getEventId());
            summary.setName(event.getName());
            summary.setOpenAt(event.getOpenAt());
            summary.setCloseAt(event.getCloseAt());
            summary.setStatus(getStatus(event, now));
            summary.setOptions(optionDao.findByEventId(event.getEventId()));
            result.add(summary);
        }
        return result;
    }

    // 행사 상태
    public EventStatus getStatus(EventDto event, LocalDateTime now) {
        if (event.isClosed()) {
            return EventStatus.CLOSED;     // 품절되어 마감
        }
        if (now.isBefore(event.getOpenAt())) {
            return EventStatus.UPCOMING;   // 오픈 전
        }
        if (!now.isBefore(event.getCloseAt())) {
            return EventStatus.CLOSED;     // 마감 시각이 지남
        }
        return EventStatus.OPEN;           // 진행 중
    }
    
 // 행사 정보 GET -- /api/events/{eventId}
    public EventDetailDto getEventDetail(Integer eventId) {
        EventDto event = eventDao.findById(eventId);
        if (event == null) {
            throw new ApplyException(ErrorCode.EVENT_NOT_FOUND);
        }

        EventDetailDto detail = new EventDetailDto();
        detail.setEventId(event.getEventId());
        detail.setName(event.getName());
        detail.setOpenAt(event.getOpenAt());
        detail.setCloseAt(event.getCloseAt());
        detail.setStatus(getStatus(event, LocalDateTime.now()));
        detail.setPickupDates(eventDao.findPickupDates(eventId));
        detail.setOptions(optionDao.findByEventId(eventId));
        return detail;
    }
    
    // 행사 삭제 -- 옵션, 수령일, 신청 내역도 함께 삭제됨(외래키)
    public void deleteEvent(Integer eventId) {
    	EventDto event = eventDao.findById(eventId);
    	if(event == null) {
    		throw new ApplyException(ErrorCode.EVENT_NOT_FOUND);
    	}
    	eventDao.delete(eventId);
    }
}