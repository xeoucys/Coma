function connectWebSocket() {

    let socket;
    let reconnectTimer;
    let disconnected = false;

	// 연결 성공 처리
	function handleOpen() {
		console.log("WebSocket 연결 성공");

		clearTimeout(reconnectTimer);

		if (disconnected) {
			disconnected = false;

			window.dispatchEvent(
			    new CustomEvent("socket-reconnected")
			);
		}
	}	
	// 서버 메시지 수신 처리
	function handleMessage(event) {
		try {
	    	const message = JSON.parse(event.data);

	    	if (message.type === "STOCK" ||
	        	message.type === "CLOSED") {

	        	window.dispatchEvent(
	        		new CustomEvent("socket-message", {
	            	detail: message
	        		})
				);
			}
		} catch (error) {
	   		console.error("메시지 처리 오류:", error);
		}
	}	
	
	// 연결 종료 및 재연결 처리
	function handleClose() {
	    disconnected = true;

	    window.dispatchEvent(
	        new CustomEvent("socket-disconnected", {
	            detail: "서버와 연결이 끊어졌습니다."
	        })
	    );

	    clearTimeout(reconnectTimer);

	    reconnectTimer = setTimeout(connect, 3000);
	}
	
	// 연결 오류 처리
	function handleError(error) {
	    console.error("WebSocket 연결 오류:", error);
	}	
	
    function connect() {

        const protocol =
            location.protocol === "https:" ? "wss:" : "ws:";

        socket = new WebSocket(
            `${protocol}//${location.host}/ws/stock`
        );
		
		socket.onopen = handleOpen;
		socket.onmessage = handleMessage;
		socket.onclose = handleClose;
		socket.onerror = handleError;

    }

    connect();
}