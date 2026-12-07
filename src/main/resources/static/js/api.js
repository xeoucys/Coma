//JSON 요청 옵션 생성
function createJsonOptions(method, request){
	return {
		method: method,
		headers: {
			"Content-Type": "application/json"
		},
		body: JSON.stringify(request)
	};
}

function checkResponse(response, message){
	if(!response.ok){
		throw new Error(message);
	}
}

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
	const response = await fetch(
		`/api/events/${eventId}/applications`,
		createJsonOptions("POST", request)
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

	checkResponse(response, `신청 내역 조회 실패: ${response.status}`);
	
    return await response.json();
}

//관리자 API (/api/admin/...)

//학생회비 납부자 등록
async function registerMember(request){
	const response = await fetch(
		`/api/admin/members`,
		createJsonOptions("POST", request)

	);
	
	checkAdminResponse(response);
	
	return await response.json();
}

//회원가입
async function adminSignup(request){
	const response = await fetch(
		`/api/admin/signup`,
		createJsonOptions("POST", request)
	);
	
	return await response.json();
}

//로그인
async function adminLogin(request){
	const response = await fetch(
		`/api/admin/login`,
		createJsonOptions("POST", request)
	);
	
	return await response.json();
}

//로그아웃
async function adminLogout(){
	const response = await fetch(
		`/api/admin/logout`,
		createJsonOptions("POST", request)
	);

	checkAdminResponse(response);

	checkResponse(response, "로그아웃에 실패했습니다.");
}

// 관리자 인증 확인
function checkAdminResponse(response) {
    if (response.status === 401) {
        window.location.replace("login.html");
        throw new Error("로그인이 필요합니다.");
    }
}

//신청자 명단 불러오기
async function getApplicants(eventId){
	const response = await fetch(`/api/admin/events/${eventId}/applications`);
	
	checkResponse(response, "서버 요청에 시패했습니다.");
	
	return await response.json();
}

//입금 여부 변경
async function updatePaid(applicationId, paid){
	const response = await fetch(
		`/api/admin/applications/${applicationId}/paid`,
		createJsonOptions("PATCH", {paid: paid})
	);
	
	checkResponse(response, "서버 요청에 시패했습니다.");
	
	return await response.json();
}

async function deleteEvent(eventId){
	const response = await fetch(`/api/admin/events/${eventId}`,
		{
			method: "DELETE"
		}
	);
	
	checkResponse(response, "행사 삭제에 실패했습니다.");
}