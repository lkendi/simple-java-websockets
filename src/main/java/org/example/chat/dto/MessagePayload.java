package org.example.chat.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Represents the JSON structure received from the frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessagePayload {
    private Long recipientId;
    private String content;
}
