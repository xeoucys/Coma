const params = new URLSearchParams(window.location.search);
const eventId = params.get("eventId");
const applyForm = document.getElementById("apply-form");
const applyButton = document.getElementById("apply-button");
const message = document.getElementById("message");


//행사 및 신청 상태 관리
let currentEvent = null;
let isSubmitting = false;
let isClosed = false;


//행사 상세 정보 불러오기
async function loadEvent() {
    if (!eventId) {
        message.textContent = "잘못된 행사 접근입니다.";
        return;
    }
    try {
        const event = await getEvent(eventId);
        currentEvent = event;
        isClosed = event.status === "CLOSED";
        renderEvent(event);
        updateApplyButton();
    } catch (error) {
        console.error(error);
        message.textContent =
            "행사 정보를 불러오지 못했습니다.";
        applyButton.disabled = true;
    }
}

//행사 정보 출력
function renderEvent(event) {
    document.getElementById("event-name").textContent =
        event.name;
    document.getElementById("event-period").textContent =
        `신청 기간: ${formatDateTime(event.openAt)} ~ ${formatDateTime(event.closeAt)}`;
    document.getElementById("event-description").textContent =
        event.description || "";
    renderOptions(event.options);
    renderPickupDates(event.pickupDates);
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

// 라디오 버튼 및 label 생성
function createRadioItem(name, value) {
    const label = document.createElement("label");
    label.className = "radio-item";

    const radio = document.createElement("input");

    radio.type = "radio";
    radio.name = name;
    radio.value = value;
    radio.required = true;

    return { label, radio };
}

// 옵션 잔여 수량에 따른 화면 상태 변경
function updateOptionState(radio, label, remainingText, remaining) {
    const isSoldOut = remaining <= 0;

    radio.disabled = isSoldOut;

    if (isSoldOut) {
        radio.checked = false;
    }

    label.classList.toggle("disabled", isSoldOut);
    remainingText.classList.toggle("sold-out", isSoldOut);

    remainingText.textContent = isSoldOut
        ? "품절"
        : `잔여 ${remaining}개`;
}

// 간식 옵션 출력
function renderOptions(options) {
    const optionList = document.getElementById("option-list");
    optionList.replaceChildren();

    options.forEach(option => {
        const { label, radio } =
            createRadioItem("optionId", option.optionId);

        const name = document.createElement("span");
        name.textContent = option.name;

        const remaining = document.createElement("span");
        remaining.className = "remaining";

        updateOptionState(
            radio,
            label,
            remaining,
            option.remaining
        );

        label.append(radio, name, remaining);
        optionList.appendChild(label);
    });
}

// 수령일 선택지 출력
function renderPickupDates(pickupDates) {
    const pickupDateList =
        document.getElementById("pickup-date-list");

    pickupDateList.replaceChildren();

    pickupDates.forEach(date => {
        const { label, radio } =
            createRadioItem("pickupDate", date);

        const dateText = document.createElement("span");
        dateText.textContent = date;

        label.append(radio, dateText);
        pickupDateList.appendChild(label);
    });
}


//신청 버튼 활성화 및 비활성화
function updateApplyButton() {
    if (isSubmitting) {
        applyButton.disabled = true;
        applyButton.textContent = "신청 중...";
        return;
    }

    // 행사 정보가 없는 경우
    if (!currentEvent) {
        applyButton.disabled = true;
        return;
    }

    // 신청 마감
    if (isClosed) {
        applyButton.disabled = true;
        applyButton.textContent = "신청 마감";
        return;
    }

    // 신청 시작 전
    if (currentEvent.status === "UPCOMING") {
        applyButton.disabled = true;
        applyButton.textContent = "신청 기간이 아닙니다";
        return;
    }

    // 모든 옵션이 품절인 경우
    const allSoldOut = currentEvent.options.every(
        option => option.remaining <= 0
    );
    if (allSoldOut) {
        applyButton.disabled = true;
        applyButton.textContent = "전체 품절";
        return;
    }

    // 수령일이 없는 경우
    if (currentEvent.pickupDates.length === 0) {
        applyButton.disabled = true;
        applyButton.textContent = "수령일 선택 불가";
        return;
    }

    // 정상적으로 신청 가능한 경우
    applyButton.disabled = false;
    applyButton.textContent = "간식 신청하기";
}


//신청 결과 팝업
function showPopup(text) {
    alert(text);
}


// 옵션 잔여 수량 갱신
function updateOptionStock(optionId, remaining) {
    const option = currentEvent.options.find(
        option => Number(option.optionId) === Number(optionId)
    );

    if (!option) {
        return;
    }

    option.remaining = remaining;

    const radios = document.querySelectorAll(
        'input[name="optionId"]'
    );

    const radio = Array.from(radios).find(
        radio => Number(radio.value) === Number(optionId)
    );

    if (!radio) {
        return;
    }

    const label = radio.closest("label");

    const remainingText =
        label.querySelector(".remaining");

    updateOptionState(
        radio,
        label,
        remainingText,
        remaining
    );

    updateApplyButton();
}


//신청 처리
async function handleSubmit(event) {
    // 페이지 새로고침 방지
    event.preventDefault();
    // 중복 요청 방지
    if (isSubmitting || applyButton.disabled) {
        return;
    }
	
	// 사용자 입력값 가져오기
	    const studentId =
	        document.getElementById("student-id").value.trim();

	    const name =
	        document.getElementById("student-name").value.trim();

	    const phone =
	        document.getElementById("phone").value.trim();

	    const selectedOption = document.querySelector(
	        'input[name="optionId"]:checked:not(:disabled)'
	    );

	    const selectedDate = document.querySelector(
	        'input[name="pickupDate"]:checked'
	    );

    const request = {
        studentId: studentId,
        name: name,
        phone: phone,
        optionId: Number(selectedOption.value),
        pickupDate: selectedDate.value

    };
	
    isSubmitting = true;
    updateApplyButton();
	
    try {

        const result = await apply(eventId, request);

        if (result.success) {
			updateOptionStock(result.optionId, result.remaining);
		}
		
		showPopup(result.message);
		
    } catch (error) {
        console.error(error);
        showPopup(error.message);

    } finally {
        isSubmitting = false;
        updateApplyButton();
    }
}

//신청 버튼 이벤트 연결
applyForm.addEventListener("submit", handleSubmit);

//페이지 실행 시 행사 정보 불러오기
loadEvent();