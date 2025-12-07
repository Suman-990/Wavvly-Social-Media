package com.social_media.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketHandler extends TextWebSocketHandler {

    // Map userId → WebSocketSession (userId is unique!)
    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = extractUserId(session);
        if (userId != null && !userId.isEmpty()) {
            WebSocketSession oldSession = sessions.put(userId, session);
            if (oldSession != null && oldSession.isOpen()) {
                try {
                    oldSession.close(CloseStatus.NORMAL.withReason("Replaced by new connection"));
                } catch (IOException e) {
                }
            }
            System.out.println("User connected: " + userId + " | Session ID: " + session.getId());
        } else {
            session.close(CloseStatus.BAD_DATA.withReason("userId is required"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String userId = extractUserId(session);
        if (userId != null) {
            sessions.remove(userId);
            System.out.println("User disconnected: " + userId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            Map<String, String> payload = mapper.readValue(message.getPayload(), Map.class);

            String fromUserId = extractUserId(session);
            String toUserId = payload.get("to");
            String content = payload.get("content");

            if (fromUserId == null || toUserId == null || content == null) {
                return;
            }

            if (!fromUserId.equals(payload.get("from"))) {
                session.sendMessage(new TextMessage("{\"error\": \"Spoofing detected\"}"));
                return;
            }

            WebSocketSession receiverSession = sessions.get(toUserId);

            // Echo back to sender (for confirmation)
            session.sendMessage(message);


            if (receiverSession != null && receiverSession.isOpen()) {
                receiverSession.sendMessage(message);
                System.out.println("Message delivered: " + fromUserId + " → " + toUserId);
            } else {
                System.out.println("User offline: " + toUserId);
            }

        } catch (Exception e) {
            e.printStackTrace();
            session.sendMessage(new TextMessage("{\"error\": \"Invalid message format\"}"));
        }
    }

    // Safely extract userId from query string
    private String extractUserId(WebSocketSession session) {
        try {
            String query = session.getUri().getQuery();
            if (query == null) return null;

            return java.util.Arrays.stream(query.split("&"))
                    .map(param -> param.split("=", 2))
                    .filter(parts -> parts.length == 2 && "userId".equals(parts[0]))
                    .map(parts -> parts[1])
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
}



