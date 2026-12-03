console.log("signin.js 실행 시작");

const uploadForm = document.getElementById("signin-form");
const message = document.getElementById("message");

console.log(uploadForm);

//회원가입
async function signIn(event){
	console.log("signIn 함수 실행");
	
	
	event.preventDefault();
	
	console.log("기본 제출 방지:", event.defaultPrevented);
	
	const loginId = 
		document.getElementById("signin-id").value.trim();
		
	const password = 
		document.getElementById("signin-password").value.trim();
		
	const signupCode = 
		document.getElementById("signin-code").value.trim();
		
	
	const request = {
		loginId: loginId,
		password: password,
		signupCode: signupCode
	};
	
	//회원가입 요청하기
	try{
		const result = await adminSignup(request);
		
		showPopup(result.message);

		if(result.success){
			window.location.href = "login.html";
		}

	} catch(error){
		console.error(error);
		showPopup(error.message);
	}
}

function showPopup(text){
	alert(text);
}

uploadForm.addEventListener("submit", signIn);
console.log("이벤트 연결 완료");