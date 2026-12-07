package com.coma.snack.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.coma.snack.dao.AdminDao;
import com.coma.snack.dao.ApplicationDao;
import com.coma.snack.dao.MemberDao;
import com.coma.snack.dto.admin.AdminDto;
import com.coma.snack.dto.admin.AdminSignupRequest;
import com.coma.snack.dto.admin.MemberDto;
import com.coma.snack.dto.admin.SummaryDto;
import com.coma.snack.dto.apply.ApplicationDto;
import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;

@Service
public class AdminService {

    private final MemberDao memberDao;
    private final AdminDao adminDao;
    private final ApplicationDao applicationDao;
    private final String signupCode;
    
    // 신청 시각 형식 지정 (0000-00-00 00:00)
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public AdminService(MemberDao memberDao, AdminDao adminDao, ApplicationDao applicationDao,
            @Value("${admin.signup-code}") String signupCode) {
    		this.memberDao = memberDao;
    		this.adminDao = adminDao;
    		this.applicationDao = applicationDao;
    		this.signupCode = signupCode;
}
    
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
    	if(!signupCode.equals(req.getSignupCode())) {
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
    
    // 신청자 명단, 옵션별 집계 조회 -> CSV 문자열
    public String toCsv(Integer eventId) {
    	StringBuilder sb = new StringBuilder();
    	
    	// 신청자 명단
    	sb.append("학번,이름,전화번호,옵션,수령일,신청 시각,간식 수령 여부\n");
    	for(ApplicationDto app : getApplications(eventId)) {
    		sb.append(csv(app.getStudentId())).append(',');
            sb.append(csv(app.getName())).append(',');
            sb.append(csv(app.getPhone())).append(',');
            sb.append(csv(app.getOptionName())).append(',');
            sb.append(app.getPickupDate()).append(',');
            sb.append(app.getAppliedAt().format(TIME_FORMAT)).append(',');
            sb.append('\n');
    	}
    	
    	sb.append('\n');
    	
    	// 옵션별 집계 수량
    	sb.append("옵션,신청 수\n");
    	for (SummaryDto summ : getSummary(eventId)) {
    		sb.append(csv(summ.getOptionName())).append(',');
    		sb.append(summ.getCount()).append('\n');
    	}
    	
    	return sb.toString();    	
    }
    
    // CSV 칸 하나
    private String csv(String value) {
    	if (value == null) {
    		return "";
    	}
    	if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
    		return  "\"" + value.replace("\"", "\"\"") + "\"";
    	}
    	return value;
    }
    
    // 개별 신청의 입금 여부 변경
    public void updatePaid(Integer applicationId, boolean paid) {
    	int updated = applicationDao.updatePaid(applicationId, paid);
    	// 변경 사항 확인, 바뀌지 않았으면 없는 신청임
    	if(updated == 0) {
    		throw new ApplyException(ErrorCode.INVALID_INPUT);
    	}
    }
}