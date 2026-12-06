package com.coma.snack.dto.event;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class EventDetailDto {
	
	private Integer eventId;
    private String name;
    private LocalDateTime openAt;
    private LocalDateTime closeAt;
    private EventStatus status;
    private List<LocalDate> pickupDates;
    private List<OptionDto> options;

    public EventDetailDto() {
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

	public EventStatus getStatus() {
		return status;
	}

	public void setStatus(EventStatus status) {
		this.status = status;
	}

	public List<LocalDate> getPickupDates() {
		return pickupDates;
	}

	public void setPickupDates(List<LocalDate> pickupDates) {
		this.pickupDates = pickupDates;
	}

	public List<OptionDto> getOptions() {
		return options;
	}

	public void setOptions(List<OptionDto> options) {
		this.options = options;
	}
    
    
}
