package com.coma.snack.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.coma.snack.websocket.StockWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final StockWebSocketHandler stockWebSocketHandler;
    
    public WebSocketConfig(StockWebSocketHandler stockWebSocketHandler) {
		this.stockWebSocketHandler = stockWebSocketHandler;
	}

	// ws://서버주소/ws/stock 으로 연결하면 StockWebSocketHandler가 처리
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(stockWebSocketHandler, "/ws/stock")
                .setAllowedOrigins("*");
    }
}