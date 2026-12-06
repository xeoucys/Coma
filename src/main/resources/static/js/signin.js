const uploadForm = document.getElementById("signin-form");
const message = document.getElementById("message");

//회원가입
async function signIn(event){
	
	event.preventDefault();
		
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