package com.coma.snack.dto.admin;

public class SummaryDto {

	private Integer optionId; // option_id
	private String optionName; // option_name
	private int count; // 신청수
	
	public SummaryDto() {
		
	}

	public Integer getOptionId() {
		return optionId;
	}

	public void setOptionId(Integer optionId) {
		this.optionId = optionId;
	}

	public String getOptionName() {
		return optionName;
	}

	public void setOptionName(String optionName) {
		this.optionName = optionName;
	}

	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}
	
	
}
