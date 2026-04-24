package com.walkingbuddy.chat_service.dto;

import com.walkingbuddy.chat_service.entity.Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    private Long id;              // Set by server after persistence
    private Long matchId;         // Which chat room
    private Long senderId;        // Who sent it
    private Long receiverId;      // Who receives it
    private String content;       // The message text
    private Message.MessageType messageType;
    private LocalDateTime timestamp;  // Set by server
    private String senderName;    // Display name (set by server)
    private Boolean isRead;

    public static ChatMessage from(Message message) {
        return ChatMessage.builder()
                .id(message.getId())
                .matchId(message.getMatchId())
                .senderId(message.getSenderId())
                .receiverId(message.getReceiverId())
                .content(message.getContent())
                .messageType(message.getMessageType())
                .timestamp(message.getCreatedAt())
                .isRead(message.getIsRead())
                .build();
    }
}