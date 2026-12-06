package com.coma.snack.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.coma.snack.dao.EventDao;
import com.coma.snack.dto.event.EventDto;
import com.coma.snack.websocket.StockNotifier;

@Component
public class EventCloseScheduler {
	
	private final EventDao eventDao;
	private final StockNotifier stockNotifier;
	
	public EventCloseScheduler(EventDao eventDao, StockNotifier stockNotifier) {
		this.eventDao = eventDao;
		this.stockNotifier = stockNotifier;
	}
	
	// 마감 확인 주기: 10초 (밀리초 단위)
	private static final long CLOSE_CHECK_INTERVAL = 10000;
	
	// 마감 시각이 지났는데 닫히지 않은 행사를 찾아 마감 처리 + 화면에 CLOSED 알림
	@Scheduled(fixedRate = CLOSE_CHECK_INTERVAL)
	public void closeExpiredEvents() {
		List<EventDto> events = eventDao.findExpiredOpenEvents(LocalDateTime.now());
		
		for(EventDto event : events) {
			eventDao.markClosed(event.getEventId());
			stockNotifier.notifyClosed(event.getEventId());
		}
	}

}
