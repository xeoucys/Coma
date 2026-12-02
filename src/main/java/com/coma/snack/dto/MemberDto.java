package com.coma.snack.dto;

public class MemberDto {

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