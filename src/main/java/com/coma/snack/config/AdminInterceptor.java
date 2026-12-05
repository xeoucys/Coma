package com.coma.snack.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.coma.snack.exception.ApplyException;
import com.coma.snack.exception.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AdminInterceptor implements HandlerInterceptor {

	// 관리자 로그인 여부를 저장하는 세션 이름
	public static final String ADMIN_SESSION = "ADMIN";
		
	// 관리자 API 요청 -> 관리자인지 확인 -> Controller로
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		HttpSession session = request.getSession(false);
		if(session == null || session.getAttribute(ADMIN_SESSION) == null) {
			throw new ApplyException(ErrorCode.ADMIN_REQUIRED);
		}
		return true;
	}
}
