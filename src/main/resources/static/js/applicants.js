const logoutButton = document.getElementById("logout-button");
const linkButton = document.getElementById("link-button");
const eventListSection = document.getElementById("event-list-section");
const eventDetailSection = document.getElementById("event-detail-section");
const backButton = document.getElementById("back-button");

const mockEvents = [
    {
        eventId: 1,
        name: "기말고사 간식 행사",
        openAt: "2026-12-09T12:00",
        closeAt: "2026-12-10T18:00",
        status: "CLOSED",
        options: [
            { optionId: 1, name: "논비건 버거", remaining: 12 },
            { optionId: 2, name: "비건 버거", remaining: 0 }
        ]
    },
	{
	        eventId: 2,
	        name: "기말고사 간식 행사",
	        openAt: "2026-12-09T12:00",
	        closeAt: "2026-12-10T18:00",
	        status: "OPEN",
	        options: [
	            { optionId: 1, name: "논비건 버거", remaining: 12 },
	            { optionId: 2, name: "비건 버거", remaining: 0 }
	        ]
	    },
		{
		        eventId: 3,
		        name: "기말고사 간식 행사",
		        openAt: "2026-12-09T12:00",
		        closeAt: "2026-12-10T18:00",
		        status: "UPCOMING",
		        options: [
		            { optionId: 1, name: "논비건 버거", remaining: 12 },
		            { optionId: 2, name: "비건 버거", remaining: 0 }
		        ]
		    }
];

// 2. 행사 상태별 안내 문구
const statusMessages = {
    OPEN: "신청 가능",
    UPCOMING: "진행 예정",
    CLOSED: "신청 마감"
};

// 3. 행사 카드 생성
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

    // 옵션별 남은 수량
    event.options.forEach(option => {
        const optionRow = document.createElement("p");

        const optionName = document.createElement("span");
        optionName.textContent = `${option.name}: `;

        const remaining = document.createElement("span");
        remaining.dataset.eventId = event.eventId;
        remaining.dataset.optionId = option.optionId;
        remaining.textContent =
            option.remaining === 0
                ? "품절"
                : `${option.remaining}개 남음`;
				remaining.classList.toggle("sold-out", option.remaining === 0);
        optionRow.append(optionName, remaining);
        card.appendChild(optionRow);
    });
	
	// 카드 하단 영역
	const footer = document.createElement("div");
	footer.className = "card-footer";

	// 행사 삭제 버튼
	const deleteButton = document.createElement("button");
	deleteButton.className = "delete-button";
	deleteButton.type = "button";
	deleteButton.textContent = "행사 삭제";

	// 행사 삭제 버튼 클릭 이벤트
	deleteButton.addEventListener("click", async (e) => {
	    e.stopPropagation();

	    if (!confirm("삭제된 행사는 복구할 수 없습니다. 삭제 전 CSV 파일을 다운로드해 주세요. 정말 삭제하시겠습니까?")) {
	        return;
	    }

	    try {
	        await deleteEvent(event.eventId);

	        card.remove();

	        alert("행사가 삭제되었습니다.");

	    } catch (error) {
	        console.error(error);
	        alert("행사 삭제에 실패했습니다.");
	    }
	});

	// 카드 하단에 행사 상태 및 삭제 버튼 추가
	footer.append(status, deleteButton);
	card.appendChild(footer);
	
	card.addEventListener("click", () => {
		showEventDetail(event);
	});
	
    return card;
}

// 4. 행사 목록 렌더링
function renderEvents(events) {
    const eventList = document.getElementById("admin-event-list");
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
            // 상세 화면
            if (option.classList.contains("option-count")) {
                option.textContent = `${message.remaining}개`;
            } else {
                // 행사 목록 화면
                option.textContent =
                    message.remaining === 0
                        ? "품절"
                        : `${message.remaining}개 남음`;
            }

            option.classList.toggle(
                "sold-out",
                message.remaining === 0
            );
        }
    });
}

// 6. CLOSED 메시지 처리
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
        }
    });
}

// 7. WebSocket 메시지 이벤트 처리
window.addEventListener("socket-message", event => {
    const message = event.detail;

    if (message.type === "STOCK") {
        updateStock(message);
    } else if (message.type === "CLOSED") {
        closeEvent(message);
    }
});

// 8. 재연결 후 최신 행사 목록 조회
window.addEventListener("socket-reconnected", async () => {
    try {
        const events = await getEvents();
        renderEvents(mockEvents);
        document.getElementById("connection-status").hidden = true;
    } catch (error) {
        console.error("행사 목록 갱신 실패:", error);

        const status = document.getElementById("connection-status");
        status.textContent = "최신 행사 정보를 불러오지 못했습니다.";
        status.hidden = false;
    }
});

// 9. WebSocket 연결 끊김 안내
window.addEventListener("socket-disconnected", event => {
    const status = document.getElementById("connection-status");
    status.textContent = event.detail;
    status.hidden = false;
});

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

//행사 상세 화면 표시
async function showEventDetail(event) {
    eventListSection.hidden = true;
    eventDetailSection.hidden = false;

    document.getElementById("event-name").textContent =
        event.name;

    document.getElementById("csv-download").href =
        `/api/admin/events/${event.eventId}/applications.csv`;

    renderOptionSummary(event);

    document.getElementById("applicant-list").replaceChildren();

    window.scrollTo(0, 0);

    // 신청자 명단 조회
    try {
        const applicants = await getApplicants(event.eventId);
        renderApplicants(applicants);

    } catch (error) {
        console.error(error);
        alert("신청자 명단 조회에 실패했습니다.");
    }
}

// 행사 목록 화면 표시
function showEventList() {
    eventListSection.hidden = false;
    eventDetailSection.hidden = true;

    window.scrollTo(0, 0);
}

// 옵션별 집계 표시
function renderOptionSummary(event) {
    const summary = document.getElementById("option-summary");

    summary.replaceChildren();

    event.options.forEach(option => {

        // 옵션 카드
        const card = document.createElement("div");
        card.className = "option-card";

        // 옵션 이름
        const name = document.createElement("h3");
        name.textContent = option.name;

        // 잔여 수량 안내
        const label = document.createElement("p");
        label.className = "option-label";
        label.textContent = "잔여 수량";

        // 잔여 수량
        const count = document.createElement("p");
        count.className = "option-count";

        count.dataset.eventId = event.eventId;
        count.dataset.optionId = option.optionId;

        // 행사 목록의 최신 잔여 수량 확인
        const remainingElement = document.querySelector(
            `.event-card [data-event-id="${event.eventId}"][data-option-id="${option.optionId}"]`
        );

        let remaining = option.remaining;

        if (remainingElement) {
            remaining =
                remainingElement.textContent === "품절"
                    ? 0
                    : parseInt(remainingElement.textContent, 10);
        }

        count.textContent = `${remaining}개`;

        count.classList.toggle("sold-out", remaining === 0);

        card.append(name, label, count);
        summary.appendChild(card);
    });
}

//신청자 정보 행 생성
function createApplicationRow(applicant) {
	const row = document.createElement("tr");
	
	const values = [
		applicant.studentId,
		applicant.name,
		applicant.optionName,
		applicant.appliedAt,
		applicant.pickupDate
	]
	
	values.forEach(value => {
		const cell = document.createElement("td");
		cell.textContent = value;
		row.appendChild(cell);
	})
	
	//입금 여부 체크박스
	const paidCell = document.createElement("td");
	const checkbox = document.createElement("input");
	
	checkbox.type = "checkbox";
	checkbox.checked = applicant.paid;
	
	checkbox.addEventListener("change", async () =>{
		const paid = checkbox.checked;
		
		checkbox.disabled = true;
		
		try {
			const result = await updatePaid(
		    	applicant.applicationId, paid
		    );

		    if (result.success === false) {
		    	throw new Error("입금 여부 변경 실패");
		    }
		    
			applicant.paid = paid;

		} catch (error) {
			checkbox.checked = applicant.paid;
			alert("입금 여부 변경에 실패했습니다.");
			console.error(error);

		} finally {
			checkbox.disabled = false;
		}
	});
	
	paidCell.appendchild(checkbox);
	row.appendChild(paidcell);
	
	return row;
}

// 신청자 명단 렌더링
function renderApplicants(applicants) {
    const applicantList =
        document.getElementById("applicant-list");

    applicantList.replaceChildren();

    if (applicants.length === 0) {
        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 6;
        cell.textContent = "신청자가 없습니다.";

        row.appendChild(cell);
        applicantList.appendChild(row);

        return;
    }

    applicants.forEach(applicant => {
        applicantList.appendChild(
            createApplicantRow(applicant)
        );
    });
}
// 로그아웃 버튼 클릭 이벤트 연결
logoutButton.addEventListener("click", logout);
linkButton.addEventListener("click", () =>{
	window.location.href = "event-management.html";
});
connectWebSocket();

backButton.addEventListener("click", showEventList);
