package com.coma.snack.dto.admin;

public class AdminSignupRequest {
	
	private String loginId; // 관리자 아이디
	private String password; // 관리자 비밀번호
	private String signupCode; // 가입코드
	
	public AdminSignupRequest() {
		
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getSignupCode() {
		return signupCode;
	}

	public void setSignupCode(String signupCode) {
		this.signupCode = signupCode;
	}
	
	

}
