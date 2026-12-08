
// 행사 상태별 안내 문구
const statusMessages = {
    OPEN: "신청 가능",
    UPCOMING: "진행 예정",
    CLOSED: "신청 마감"
};

// 옵션별 잔여 수량 요소 생성
function createOptionRow(eventId, option) {
    const optionRow = document.createElement("p");

    const optionName = document.createElement("span");
    optionName.textContent = `${option.name}: `;

    const remaining = document.createElement("span");
    remaining.dataset.eventId = eventId;
    remaining.dataset.optionId = option.optionId;

    remaining.textContent =
        option.remaining === 0
            ? "품절"
            : `${option.remaining}개 남음`;

    remaining.classList.toggle("sold-out", option.remaining === 0);

    optionRow.append(optionName, remaining);

    return optionRow;
}

// 행사 카드 생성
function createEventCard(event) {
    const card = document.createElement("article");
    card.className = "event-card";
    card.dataset.eventId = event.eventId;

    // 행사 이름
    const title = document.createElement("h2");
    title.textContent = event.name;
    card.appendChild(title);

    // 신청 기간
    const period = document.createElement("p");
    period.textContent =
        `신청 기간: ${event.openAt.replace("T", " ")} ~ ${event.closeAt.replace("T", " ")}`;
    card.appendChild(period);

    // 행사 상태
    const status = document.createElement("p");
    status.className = `event-status ${event.status}`;
    status.textContent = statusMessages[event.status] || "상태 확인 필요";
    card.appendChild(status);

    // 옵션별 남은 수량
    event.options.forEach(option => {
        card.appendChild(createOptionRow(event.eventId, option));
    });

	if (event.status === "UPCOMING" || event.status === "CLOSED") {
	    const cover = document.createElement("div");
	    cover.className = "card-cover";
	    card.appendChild(cover);
	}
	
	card.addEventListener("click", () => {
		
		if(!status.classList.contains("OPEN")){
			return;
		}
		
		window.location.href = `event.html?eventId=${encodeURIComponent(event.eventId)}`;
	})
	
    return card;
}

// 행사 목록 렌더링
function renderEvents(events) {
    const eventList = document.getElementById("event-list");
    eventList.replaceChildren();

    if (events.length === 0) {
        eventList.textContent =
            "현재 진행 중이거나 예정된 행사가 없습니다.";
        return;
    }

    events.forEach(event => {
        eventList.appendChild(createEventCard(event));
    });
}

// STOCK 메시지 처리
function updateStock(message) {
    const options = document.querySelectorAll(
        "[data-event-id][data-option-id]"
    );

    options.forEach(option => {
        if (
            option.dataset.eventId === String(message.eventId) &&
            option.dataset.optionId === String(message.optionId)
        ) {
            option.textContent =
                message.remaining === 0
                    ? "품절"
                    : `${message.remaining}개 남음`;
					option.classList.toggle("sold-out", message.remaining === 0);
        }
    });
}

// CLOSED 메시지 처리
function closeEvent(message) {
    const cards = document.querySelectorAll(
        ".event-card[data-event-id]"
    );

    cards.forEach(card => {
        if (card.dataset.eventId === String(message.eventId)) {

            const status = card.querySelector(".event-status");

            if (status) {
                status.className = "event-status CLOSED";
                status.textContent = statusMessages.CLOSED;
            }
            // 마감된 행사에 커버 추가
            if (!card.querySelector(".card-cover")) {
                const cover = document.createElement("div");
                cover.className = "card-cover";
                card.appendChild(cover);
            }
        }
    });
}

// WebSocket 메시지 이벤트 처리
window.addEventListener("socket-message", event => {
    const message = event.detail;

    if (message.type === "STOCK") {
        updateStock(message);
    } else if (message.type === "CLOSED") {
        closeEvent(message);
    }
});

// 재연결 후 최신 행사 목록 조회
window.addEventListener("socket-reconnected", async () => {
    try {
        const events = await getEvents();
        renderEvents(events);
        document.getElementById("connection-status").hidden = true;
    } catch (error) {
        console.error("행사 목록 갱신 실패:", error);

        const status = document.getElementById("connection-status");
        status.textContent = "최신 행사 정보를 불러오지 못했습니다.";
        status.hidden = false;
    }
});

// WebSocket 연결 끊김 안내
window.addEventListener("socket-disconnected", event => {
    const status = document.getElementById("connection-status");
    status.textContent = event.detail;
    status.hidden = false;
});
connectWebSocket();

document.getElementById("my-page").addEventListener("click", () => {
    window.location.href = "my.html";
});

document.getElementById("signin-button").addEventListener("click", () => {
	window.location.href = "signin.html";
});

document.getElementById("login-button").addEventListener("click", () => {
	window.location.href = "login.html";
})