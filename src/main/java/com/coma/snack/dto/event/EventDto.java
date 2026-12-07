package com.coma.snack.dto.event;

import java.time.LocalDateTime;

public class EventDto {
	
	private Integer eventId;
    private String name;
    private LocalDateTime openAt;
    private LocalDateTime closeAt;
    private boolean closed;

    public EventDto() {
    }

	public Integer getEventId() {
		return eventId;
	}

	public void setEventId(Integer eventId) {
		this.eventId = eventId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public LocalDateTime getOpenAt() {
		return openAt;
	}

	public void setOpenAt(LocalDateTime openAt) {
		this.openAt = openAt;
	}

	public LocalDateTime getCloseAt() {
		return closeAt;
	}

	public void setCloseAt(LocalDateTime closeAt) {
		this.closeAt = closeAt;
	}

	public boolean isClosed() {
		return closed;
	}

	public void setClosed(boolean closed) {
		this.closed = closed;
	}
    
    
}
