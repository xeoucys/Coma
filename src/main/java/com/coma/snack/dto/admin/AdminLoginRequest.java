package com.coma.snack.dto.admin;

public class AdminLoginRequest {
	
	private String loginId; // 관리자 아이디
	private String password; // 관리자 비밀번호
	
	public AdminLoginRequest() {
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

	
	
}
