package org.example.chat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.chat.dto.MessagePayload;
import org.example.chat.model.ChatMessage;
import org.example.chat.model.User;
import org.example.chat.repo.MessageRepository;
import org.example.chat.repo.UserRepository;
import org.example.chat.websocket.WebSocketSessionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final WebSocketSessionManager sessionManager;
    private final ObjectMapper objectMapper;

    /**
     * Processes a message from a specific sender:
     * 1. Validates the user.
     * 2. Persists message to DB.
     * 3. Attempts to deliver via WebSocket.
     */
    @Transactional
    public void processMessage(String senderUsername, MessagePayload payload) throws Exception {
        // 1. Identify Sender
        User sender = userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        // 2. Persist Message
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSenderId(sender.getId());
        chatMessage.setRecipientId(payload.getRecipientId());
        chatMessage.setContent(payload.getContent());

        ChatMessage savedMsg = messageRepository.save(chatMessage);

        // 3. Construct Outgoing JSON
        String outgoingJson = objectMapper.writeValueAsString(Map.of(
                "senderId", sender.getId(),
                "senderName", sender.getUsername(),
                "content", savedMsg.getContent(),
                "timestamp", savedMsg.getSentAt().toString()
        ));

        // 4. Delegate Delivery to Session Manager
        sessionManager.sendMessageToUser(payload.getRecipientId(), outgoingJson);
    }
}
