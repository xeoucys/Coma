package com.coma.snack.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.coma.snack.dao.MemberDao;
import com.coma.snack.dto.MemberDto;

@Service
public class AdminService {

    @Autowired
    private MemberDao memberDao;

    // 납부자 명단 저장
    public void registerMembers(List<MemberDto> members) {
        memberDao.insertAll(members);
    }
}