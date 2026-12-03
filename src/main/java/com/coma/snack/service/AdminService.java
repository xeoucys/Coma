package com.coma.snack.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.coma.snack.dao.AdminDao;
import com.coma.snack.dao.MemberDao;
import com.coma.snack.dto.AdminSignupRequest;
import com.coma.snack.dao.ApplicationDao;
import com.coma.snack.dto.MemberDto;
import com.coma.snack.dto.AdminDto;
import com.coma.snack.dto.ApplicationDto;
import com.coma.snack.dto.SummaryDto;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;

@Service
public class AdminService {

    @Autowired
    private MemberDao memberDao;
    
    @Autowired
    private AdminDao adminDao;
    
    @Autowired
    private ApplicationDao applicationDao;

    @Value("${admin.signup-code}")
    private String signupCode;

    // 납부자 명단 저장
    public void registerMembers(List<MemberDto> members) {
        memberDao.insertAll(members);
    }
    
    // 관리자 회원가입
    public void signup(AdminSignupRequest req) {
    	// 1. 존재하는 아이디인지
    	if(adminDao.existsByLoginId(req.getLoginId())) {
    		throw new ApplyException(ErrorCode.DUPLICATE_LOGIN_ID);
    	}
    	
    	// 2. 가입코드가 맞는지
    	if(!signupCode.equals(req.getLoginId())) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    	
    	// 3. 비밀번호를 해시로 저장
    	try {
    		adminDao.insert(req.getLoginId(), hash(req.getPassword()));
    	} catch (DuplicateKeyException e) {
    		throw new ApplyException(ErrorCode.DUPLICATE_LOGIN_ID);
    	}
    	
    }
    
    // 관리자 로그인
    public boolean login(String loginId, String password) {
    	AdminDto admin = adminDao.findByLoginId(loginId);
    	if(admin == null) return false;
    	return admin.getPasswordHash().equals(hash(password));
    }
    
    // 비밀번호 to SHA-256 해시
    private String hash(String password) {
    	 try {
             MessageDigest md = MessageDigest.getInstance("SHA-256");
             byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));

             StringBuilder hexString = new StringBuilder();
             for (byte b : digest) {
                 hexString.append(String.format("%02x", b));
             }
             return hexString.toString();
         } catch (NoSuchAlgorithmException e) {
             throw new IllegalStateException("SHA-256 알고리즘을 찾을 수 없습니다.", e);
         }
    }
    
    // 행사 신청자 명단 조회
    public List<ApplicationDto> getApplications(Integer eventId) {
    	return applicationDao.findByEvent(eventId);
    }
    
    // 행사 옵션별 신청 수량 조회
    public List<SummaryDto> getSummary(Integer eventId) {
    	return applicationDao.countByOption(eventId);
    }
}