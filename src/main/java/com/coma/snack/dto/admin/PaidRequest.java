package com.coma.snack.dto.admin;

public class PaidRequest {

    private boolean paid; // 입금 여부

    public PaidRequest() {
    	
    }

	public Boolean getPaid() {
		return paid;
	}

	public void getPaid(Boolean paid) {
		this.paid = paid;
	}

    
}