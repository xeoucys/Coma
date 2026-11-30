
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

async function getMyApplications(studentId, name){
	const response = await fetch(`/api/appications?studentId=${studentId}&name=${name}`);
	
	return await response.json();
}
// 2순위 이후
// - getMyApplications(studentId, name) → GET /api/applications
// - 관리자 API (/api/admin/...)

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
	
	return await response.json();
}
// 요청·응답 형식: docs/design-server-api.md 4-2
