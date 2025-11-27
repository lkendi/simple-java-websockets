package org.example.chat.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.chat.dto.MessagePayload;
import org.example.chat.model.User;
import org.example.chat.repo.UserRepository;
import org.example.chat.service.ChatService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.security.Principal;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatService chatService;
    private final WebSocketSessionManager sessionManager;
    private final UserRepository userRepository; // Needed only to resolve Principal to ID on connect
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        User user = getUserFromSession(session);
        if (user != null) {
            sessionManager.addSession(user.getId(), session);
        } else {
            session.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Principal principal = session.getPrincipal();

        if (principal == null) {
            log.error("Unauthorized message attempt");
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        try {
            // Parse Payload
            MessagePayload payload = objectMapper.readValue(message.getPayload(), MessagePayload.class);

            // Delegate to Service Layer
            chatService.processMessage(principal.getName(), payload);

        } catch (Exception e) {
            log.error("Error processing message", e);
            session.sendMessage(new TextMessage("Error processing message: " + e.getMessage()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        User user = getUserFromSession(session);
        if (user != null) {
            sessionManager.removeSession(user.getId());
        }
    }

    private User getUserFromSession(WebSocketSession session) {
        Principal principal = session.getPrincipal();
        if (principal == null) return null;
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }
}