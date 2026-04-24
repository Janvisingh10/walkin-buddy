package com.walkingbuddy.chat_service.controller;

import com.walkingbuddy.chat_service.dto.ChatMessage;
import com.walkingbuddy.chat_service.entity.Message;
import com.walkingbuddy.chat_service.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send/{matchId}")
    public void sendMessage(
            @DestinationVariable Long matchId,
            @Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {

        log.info("WebSocket message received — matchId: {}, senderId: {}, content: {}",
                matchId, chatMessage.getSenderId(),
                chatMessage.getContent().substring(0,
                        Math.min(chatMessage.getContent().length(), 50)));

        chatMessage.setMatchId(matchId);

        Message savedMessage = chatService.saveMessage(chatMessage);

        ChatMessage response = ChatMessage.from(savedMessage);
        response.setTimestamp(LocalDateTime.now());

        String sessionId = headerAccessor.getSessionId();
        log.debug("Message from session: {}", sessionId);

        String destination = "/topic/chat.room." + matchId;
        messagingTemplate.convertAndSend(destination, response);

        log.info("Broadcast message id: {} to destination: {}",
                savedMessage.getId(), destination);
    }

    @MessageMapping("/chat.join/{matchId}")
    public void userJoined(
            @DestinationVariable Long matchId,
            @Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {

        log.info("User {} joined chat room for matchId: {}",
                chatMessage.getSenderId(), matchId);

        chatService.markMessagesAsRead(matchId, chatMessage.getSenderId());

        Message systemMsg = chatService.createSystemMessage(
                matchId,
                chatMessage.getSenderId(),
                chatMessage.getReceiverId(),
                "User " + chatMessage.getSenderId() + " joined the chat"
        );

        ChatMessage joinNotification = ChatMessage.from(systemMsg);
        joinNotification.setTimestamp(LocalDateTime.now());

        messagingTemplate.convertAndSend(
                "/topic/chat.room." + matchId,
                joinNotification
        );
    }

    @MessageMapping("/chat.private/{receiverId}")
    public void sendPrivateMessage(
            @DestinationVariable Long receiverId,
            @Payload ChatMessage chatMessage) {

        log.info("Private message from {} to {}",
                chatMessage.getSenderId(), receiverId);

        chatMessage.setReceiverId(receiverId);
        Message savedMessage = chatService.saveMessage(chatMessage);
        ChatMessage response = ChatMessage.from(savedMessage);
        response.setTimestamp(LocalDateTime.now());

        messagingTemplate.convertAndSendToUser(
                String.valueOf(receiverId),
                "/queue/messages",
                response
        );

        log.info("Private message sent to userId: {}", receiverId);
    }

    @MessageMapping("/chat.typing/{matchId}")
    public void typingIndicator(
            @DestinationVariable Long matchId,
            @Payload ChatMessage chatMessage) {

        ChatMessage typingSignal = ChatMessage.builder()
                .matchId(matchId)
                .senderId(chatMessage.getSenderId())
                .messageType(Message.MessageType.SYSTEM)
                .content("typing")
                .timestamp(LocalDateTime.now())
                .build();

        messagingTemplate.convertAndSend(
                "/topic/chat.typing." + matchId,
                typingSignal
        );
    }
}