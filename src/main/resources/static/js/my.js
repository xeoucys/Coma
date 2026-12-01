const myForm = document.getElementById("my-form");
const viewButton = document.getElementById("view-button");
const message = document.getElementById("message");
const eventList = document.getElementById("my-list");
const myCards = document.querySelector(".my-cards");

console.log("my.js 실행됨");

let isSubmitting=false;

// 행사 카드 생성
function createMyCard(event) {

    const card = document.createElement("article");
    card.className = "my-card";
    card.dataset.eventId = event.eventId;

    // 행사 이름
    const title = document.createElement("h3");
    title.textContent = event.name;
    card.appendChild(title);

    // 신청 옵션
    const optionName = document.createElement("p");
    optionName.textContent = "신청 옵션: " + event.optionName;
    card.appendChild(optionName);

    // 신청 시각
    const appliedAt = document.createElement("p");
    appliedAt.textContent = "신청 시각: " 
        + formatDateTime(event.appliedAt);
    card.appendChild(appliedAt);

    // 수령일
    const pickupDate = document.createElement("p");
    pickupDate.textContent = "수령일: " + event.pickupDate;
    card.appendChild(pickupDate);

    return card;
}

//신청 날짜 형식 지정
function formatDateTime(dateTime) {
    if (!dateTime) {
        return "";
    }
    return dateTime
        .replace("T", " ")
        .substring(0, 16);
}

//행사 정보 렌더링
async function renderEvents(studentId, name){
	const events = await getMyApplications(studentId, name);
	
	eventList.replaceChildren();
	
	myCards.hidden = false;
	
	if(events.length === 0){
		eventList.textContent = 
			"신청한 간식 사업이 없습니다.";
			
		return;
	}	
	
	events.forEach(event =>{
		eventList.appendChild(createMyCard(event));
	});
}

//조회 버튼 활성화 및 비활성화
function updateViewButton() {
    if (isSubmitting) {
        viewButton.disabled = true;
        viewButton.textContent = "조회하는 중...";
        return;
    }

    const studentId =
        document.getElementById("my-id").value.trim();

    const name =
        document.getElementById("my-name").value.trim();

    console.log("학번:", studentId);
    console.log("이름:", name);

    if (!studentId || !name) {
        viewButton.disabled = true;
    } else {
        viewButton.disabled = false;
    }

    console.log("버튼 비활성화 여부:", viewButton.disabled);

    viewButton.textContent = "조회하기";
}

//조회 요청 처리
async function handleSubmit(event){
	//페이지 새로고침 방지
	event.preventDefault();
	
	//중복 요청 방지
	if (isSubmitting || viewButton.disabled){
		return;
	}
	
	const studentId =
	    document.getElementById("my-id").value.trim();

	const name =
	    document.getElementById("my-name").value.trim();
		
	isSubmitting = true;
	updateViewButton();
	
	message.textContent = "";
	eventList.hidden = true;
	eventList.replaceChildren();
	
	try{
		await renderEvents(studentId, name);
	} catch(error){
		console.error(error);
		message.textContent = "신청 내역 조회에 실패했습니다."
	}finally {
		isSubmitting = false;
		updateViewButton();
	}
}


//등록 버튼 및 입력 이벤트 연결
myForm.addEventListener("submit", handleSubmit);
myForm.addEventListener("input", updateViewButton);

//페이지 실행 시 초기화
updateViewButton();
