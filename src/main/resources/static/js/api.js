const HTTP_UNAUTHORIZED = 401;

// 행사 목록과 옵션별 남은 수량 조회
async function getEvents(){
	const response = await fetch("/api/events");
	
	return await response.json();
}
// 신청 화면용 행사 정보 조회
async function getEvent(eventId){
	const response = await fetch(`/api/events/${eventId}`);
	
	return await response.json();
}
// 행사 신청
async function apply(eventId, request){
	const response = await fetch(`/api/events/${eventId}/applications`,
		{
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(request)
		}
	);
	
	return await response.json();
}

// 간식 신청 정보 조회
async function getMyApplications(studentId, name) {

    const params = new URLSearchParams({
        studentId: studentId,
        name: name
    });

    const response = await fetch(`/api/applications?${params}`);

    if (!response.ok) {
        throw new Error(`신청 내역 조회 실패: ${response.status}`);
    }

    return await response.json();
}

//관리자 API (/api/admin/...)

//학생회비 납부자 등록
async function registerMember(request){
	const response = await fetch(`/api/admin/members`,
		{
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(request)
			
		}
	);
	
	checkAdminResponse(response);
	
	return await response.json();
}

//회원가입
async function adminSignup(request){
	const response = await fetch(`/api/admin/signup`,
		{
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(request)
		}
	);
	
	return await response.json();
}

//로그인
async function adminLogin(request){
	const response = await fetch(`/api/admin/login`,
		{
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(request)
		}
	);
	
	return await response.json();
}

//로그아웃
async function adminLogout(){
	const response = await fetch("/api/admin/logout", {
	        method: "POST"
	    });

	    checkAdminResponse(response);

	    if (!response.ok) {
	        throw new Error("로그아웃에 실패했습니다.");
	    }
}

// 관리자 인증 확인
function checkAdminResponse(response) {
    if (response.status === HTTP_UNAUTHORIZED) {
        window.location.replace("login.html");
        throw new Error("로그인이 필요합니다.");
    }
}

//신청자 명단 불러오기
async function getApplicants(eventId){
	const response = await fetch(`/api/admin/events/${eventId}/applications`);
	
	if (!response.ok) {
	    throw new Error("서버 요청에 실패했습니다.");
	}
	
	return await response.json();
}

//입금 여부 변경
async function updatePaid(applicationId, paid){
	const response = await fetch(`/api/admin/applications/${applicationId}/paid`,
		{
			method: "PATCH",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify({paid: paid})
		}
	);
	
	if (!response.ok) {
	    throw new Error("서버 요청에 실패했습니다.");
	}
	
	return await response.json();
}

async function deleteEvent(eventId){
	const response = await fetch(`/api/admin/events/${eventId}`,
		{
			method: "DELETE"
		}
	);
	
	if(!response.ok){
		throw new Error("행사 삭제에 실패했습니다.");
	}
}