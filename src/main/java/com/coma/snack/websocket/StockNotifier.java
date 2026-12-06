package com.coma.snack.websocket;

import org.springframework.stereotype.Component;

import com.coma.snack.dto.StockMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class StockNotifier {

    private final StockWebSocketHandler stockWebSocketHandler;
    private final ObjectMapper objectMapper;
    
    public StockNotifier(StockWebSocketHandler stockWebSocketHandler, ObjectMapper objectMapper) {
    	this.stockWebSocketHandler = stockWebSocketHandler;
    	this.objectMapper = objectMapper;
    }

    // 남은 수량이 바뀌었다고 모든 화면에 알리기
    public void notifyStock(Integer eventId, Integer optionId, int remaining) {
        StockMessage message = new StockMessage();
        message.setType("STOCK");
        message.setEventId(eventId);
        message.setOptionId(optionId);
        message.setRemaining(remaining);
        send(message);
    }
    
    // 행사 마감 모든 화면에 알리기
    public void notifyClosed(Integer eventId) {
        StockMessage message = new StockMessage();
        message.setType("CLOSED");
        message.setEventId(eventId);
        send(message);
    }
    
    private void send(StockMessage message) {
    	try {
            String json = objectMapper.writeValueAsString(message); //객체->JSON
            stockWebSocketHandler.broadcast(json);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}