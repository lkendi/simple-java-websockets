package org.example.chat.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the lifecycle of active WebSocket sessions.
 * Responsible for adding, removing, and retrieving sessions by User ID.
 */
@Slf4j
@Component
public class WebSocketSessionManager {

    // Thread-safe map: UserId -> WebSocketSession
    private final Map<Long, WebSocketSession> activeSessions = new ConcurrentHashMap<>();

    public void addSession(Long userId, WebSocketSession session) {
        activeSessions.put(userId, session);
        log.info("Session added for User ID: {}", userId);
    }

    public void removeSession(Long userId) {
        if (userId != null) {
            activeSessions.remove(userId);
            log.info("Session removed for User ID: {}", userId);
        }
    }

    /**
     * Sends a message to a specific user if they are connected.
     */
    public void sendMessageToUser(Long recipientId, String jsonMessage) {
        WebSocketSession session = activeSessions.get(recipientId);

        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new org.springframework.web.socket.TextMessage(jsonMessage));
            } catch (IOException e) {
                log.error("Failed to send message to User ID: {}", recipientId, e);
            }
        } else {
            log.debug("User ID {} is offline. Message not sent via WS.", recipientId);
        }
    }
}