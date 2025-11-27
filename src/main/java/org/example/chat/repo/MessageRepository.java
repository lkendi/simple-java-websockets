package org.example.chat.repo;

import org.example.chat.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<ChatMessage, Long> {

    // Fetch the full conversation history between two users, ordered by time
    @Query("SELECT m FROM ChatMessage m WHERE " +
            "(m.senderId = :user1Id AND m.recipientId = :user2Id) OR " +
            "(m.senderId = :user2Id AND m.recipientId = :user1Id) " +
            "ORDER BY m.sentAt ASC")
    List<ChatMessage> findConversation(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
}
