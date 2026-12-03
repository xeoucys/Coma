const params = new URLSearchParams(window.location.search);
const uploadForm = document.getElementById("members-form");
const uploadButton = document.getElementById("upload-button");
const message = document.getElementById("message");
const logoutButton = document.getElementById("logout-button");

let isSubmitting = false;

//등록 버튼 활성화 및 비활성화
function updateRegisterButton() {
    if (isSubmitting) {
        uploadButton.disabled = true;
        uploadButton.textContent = "등록 중...";
        return;
    }

    const studentId = 
        document.getElementById("member-id").value.trim();

    const name = 
        document.getElementById("member-name").value.trim();

    if (!studentId || !name) {
        uploadButton.disabled = true;
    } else {
        uploadButton.disabled = false;
    }

    uploadButton.textContent = "학생회비 납부자 등록하기";
}

//학생회비 납부자 등록 처리
async function handleSubmit(event){
	// 페이지 새로고침 방지
	event.preventDefault();
	
	//중복 요청 방지
	if(isSubmitting || uploadButton.disabled){
		return;
	}	

	const studentId =
		document.getElementById("member-id").value.trim();
		
	const name =
		document.getElementById("member-name").value.trim();
	
	const request = {
		studentId: studentId,
		name: name
	};
	
	isSubmitting = true;
	updateRegisterButton();
	
	//`/api/admin/member 요청 결과 수정 요청하기
	
	try{
		const result = await registerMember(request);
			
		if(result.success){
			await loadMembers();
		}
			
		showPopup(result.message);
		
	} catch(error){
		console.error(error);
		showPopup(error.message);
		
	} finally{
		isSubmitting = false;
		updateRegisterButton();
	}
}

//등록 결과 팝업
function showPopup(text){
	alert(text);	
}

// 로그아웃 처리
async function logout() {
    try {
        await adminLogout();
        window.location.replace("login.html");
    } catch (error) {
        console.error(error);
        alert(error.message);
    }
}

//등록 버튼 및 입력 이벤트 연결
uploadForm.addEventListener("submit", handleSubmit);
uploadForm.addEventListener("input", updateRegisterButton);
logoutButton.addEventListener("click", logout);

//페이지 실행 시 초기화
updateRegisterButton();
loadMembers();