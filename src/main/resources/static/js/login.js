const loginForm = document.getElementById("login-form");
const message = document.getElementById("message");

async function login(event){
	
	event.preventDefault();
	
	const loginId = 
		document.getElementById("signin-id").value.trim();
		
	const password = 
		document.getElementById("signin-password").value.trim();
	
	const request = {
		loginId: loginId,
		password: password,
	};
	
	//로그인 요청하기
	try {
	    const result = await adminLogin(request);

	    showPopup(result.message);

	    if (result.success === true) {
	        window.location.href = "applicants.html";
	    }
	} catch (error) {
	    console.error(error);
	    showPopup(error.message);
	}
}

function showPopup(text){
	alert(text);
}

loginForm.addEventListener("submit", login);