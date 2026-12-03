const uploadForm = document.getElementById("login-form");
const message = document.getElementById("message");

//회원가입
async function logIn(){
	const loginId = 
		document.getElementById("siginin-id").value.trim();
		
	const password = 
		document.getElementById("signin-password").value.trim();
	
	const request = {
		loginId: loginId,
		password: password,
	};
	
	//로그인 요청하기
	try{
		const result = await adminLogin(request);
		
		showPopup(result.message);
		
		window.location.href = "applicants.html";
	} catch(error){
		console.error(error);
		showPopup(error.message);
	}
}

function showPopup(text){
	alert(text);
}

uploadForm.addEventListener("submit", logIn);