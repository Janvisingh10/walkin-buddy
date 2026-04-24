package com.walkingbuddy.chat_service.controller;

import com.walkingbuddy.chat_service.dto.MessageResponse;
import com.walkingbuddy.chat_service.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class MessageRestController {

    private final ChatService chatService;

    @GetMapping("/{matchId}/history")
    public ResponseEntity<List<MessageResponse>> getChatHistory(
            @PathVariable Long matchId,
            @RequestHeader("X-User-Id") Long userId) {

        chatService.markMessagesAsRead(matchId, userId);

        return ResponseEntity.ok(chatService.getChatHistory(matchId));
    }

    @GetMapping("/{matchId}/recent")
    public ResponseEntity<List<MessageResponse>> getRecentMessages(
            @PathVariable Long matchId,
            @RequestHeader("X-User-Id") Long userId) {

        chatService.markMessagesAsRead(matchId, userId);
        return ResponseEntity.ok(chatService.getRecentMessages(matchId));
    }

    @GetMapping("/{matchId}/unread")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @PathVariable Long matchId,
            @RequestHeader("X-User-Id") Long userId) {

        long count = chatService.getUnreadCount(matchId, userId);
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @PutMapping("/{matchId}/read")
    public ResponseEntity<Map<String, String>> markAsRead(
            @PathVariable Long matchId,
            @RequestHeader("X-User-Id") Long userId) {

        chatService.markMessagesAsRead(matchId, userId);
        return ResponseEntity.ok(Map.of("message", "Messages marked as read"));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "chat-service"
        ));
    }
}