package com.coma.snack.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coma.snack.dto.MemberDto;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;
import com.coma.snack.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // 납부자 명단 등록 (members.html)
    // TODO: 관리자 로그인 확인은 3순위에서 추가
    @PostMapping("/members")
    public void registerMembers(@RequestBody List<MemberDto> members) {
        if (members == null || members.isEmpty()) {
            throw new ApplyException(ErrorCode.INVALID_INPUT);
        }
        for (MemberDto member : members) {
            if (member.getStudentId() == null || !member.getStudentId().matches("\\d{7}")) {
                throw new ApplyException(ErrorCode.INVALID_INPUT);
            }
            if (member.getName() == null || member.getName().isBlank()) {
                throw new ApplyException(ErrorCode.INVALID_INPUT);
            }
        }
        adminService.registerMembers(members);
    }
}