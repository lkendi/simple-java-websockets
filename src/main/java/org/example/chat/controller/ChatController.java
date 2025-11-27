package org.example.chat.controller;

import lombok.RequiredArgsConstructor;
import org.example.chat.model.ChatMessage;
import org.example.chat.model.User;
import org.example.chat.repo.MessageRepository;
import org.example.chat.repo.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChatController {

    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    /**
     * GET /api/users
     * Returns a list of all other users (excluding the current user).
     * Useful for building a "Contacts" list in the UI.
     */
    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers(Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();

        List<Map<String, Object>> users = userRepository.findAll().stream()
                .filter(user -> !user.getUsername().equals(principal.getName())) // Exclude self
                .map(user -> Map.of(
                        "id", (Object) user.getId(),
                        "username", user.getUsername()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

    /**
     * GET /api/messages/{otherUserId}
     * Returns the chat history between the current user and the specified user.
     */
    @GetMapping("/messages/{otherUserId}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable Long otherUserId, Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();

        User currentUser = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<ChatMessage> history = messageRepository.findConversation(currentUser.getId(), otherUserId);
        return ResponseEntity.ok(history);
    }
}