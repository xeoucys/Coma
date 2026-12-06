package com.coma.snack.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coma.snack.dto.event.EventDetailDto;
import com.coma.snack.dto.event.EventSummaryDto;
import com.coma.snack.service.EventService;

@RestController
@RequestMapping("/api/events")
public class EventController {
	
    private final EventService eventService;
    
    public EventController(EventService eventService) {
    	this.eventService = eventService;
    }

    // 행사 목록과 옵션별 남은 수량 (index.html)
    @GetMapping
    public List<EventSummaryDto> getEvents() {
        return eventService.getEvents();
    }
    
 // 신청 화면용 행사 정보 (event.html)
    @GetMapping("/{eventId}")
    public EventDetailDto getEvent(@PathVariable("eventId") Integer eventId) {
        return eventService.getEventDetail(eventId);
    }
    
}
