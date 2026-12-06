package com.coma.snack.dto.admin;

public class AdminDto {
	
	private Integer adminId; // 관리자 id (번호)
	private String loginId; // 로그인 id (계정)
	private String passwordHash; // 해시로 바꾼 비밀번호
	
	public AdminDto() {
		
	}

	public Integer getAdminId() {
		return adminId;
	}

	public void setAdminId(Integer adminId) {
		this.adminId = adminId;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}
	
	

}
