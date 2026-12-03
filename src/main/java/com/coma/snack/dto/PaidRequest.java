package com.coma.snack.dto;

public class PaidRequest {

    private boolean paid; // 입금 여부

    public PaidRequest() {
    	
    }

	public boolean isPaid() {
		return paid;
	}

	public void setPaid(Boolean paid) {
		this.paid = paid;
	}

    
}