package com.coma.snack.dto.admin;

public class MemberDto {

	// 학번 형식: 숫자 7자리
    public static final String STUDENT_ID_PATTERN = "\\d{7}";
	
    private String studentId; // 학번
    private String name; // 이름

    public MemberDto() {
    }

	public String getStudentId() {
		return studentId;
	}

	public void setStudentId(String studentId) {
		this.studentId = studentId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

    
}