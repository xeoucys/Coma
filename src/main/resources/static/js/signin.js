//회원가입
async function signIn(){
	const loginId = 
		document.getElementById("siginin-id").value.trim();
		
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
		const result = await adminSignIn(request);
		
		showPopup(result.message);
		
		window.location.href = `login.html`;
	} catch(error){
		console.error(error);
		showPopup(error.message);
	}
}

function showPopup(text){
	alert(text);
}

uploadForm.addEventListener("submit", signIn);