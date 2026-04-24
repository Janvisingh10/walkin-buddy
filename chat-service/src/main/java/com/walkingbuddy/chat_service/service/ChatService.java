package com.walkingbuddy.chat_service.service;

import com.walkingbuddy.chat_service.dto.ChatMessage;
import com.walkingbuddy.chat_service.dto.MessageResponse;
import com.walkingbuddy.chat_service.entity.Message;
import com.walkingbuddy.chat_service.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final MessageRepository messageRepository;

    @Transactional
    public Message saveMessage(ChatMessage chatMessage) {

        Message message = Message.builder()
                .matchId(chatMessage.getMatchId())
                .senderId(chatMessage.getSenderId())
                .receiverId(chatMessage.getReceiverId())
                .content(chatMessage.getContent())
                .messageType(chatMessage.getMessageType() != null
                        ? chatMessage.getMessageType()
                        : Message.MessageType.TEXT)
                .isRead(false)
                .build();

        Message saved = messageRepository.save(message);

        log.info("Message saved — id: {}, matchId: {}, senderId: {}, receiverId: {}",
                saved.getId(), saved.getMatchId(),
                saved.getSenderId(), saved.getReceiverId());

        return saved;
    }

    public List<MessageResponse> getChatHistory(Long matchId) {
        return messageRepository
                .findByMatchIdOrderByCreatedAtAsc(matchId)
                .stream()
                .map(MessageResponse::from)
                .collect(Collectors.toList());
    }

    public List<MessageResponse> getRecentMessages(Long matchId) {

        List<Message> messages = messageRepository.findLast50Messages(matchId);

        java.util.Collections.reverse(messages);

        return messages.stream()
                .map(MessageResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markMessagesAsRead(Long matchId, Long userId) {
        int updated = messageRepository.markMessagesAsRead(matchId, userId);
        log.info("Marked {} messages as read for userId: {} in matchId: {}",
                updated, userId, matchId);
    }

    public long getUnreadCount(Long matchId, Long userId) {
        return messageRepository
                .countByMatchIdAndReceiverIdAndIsReadFalse(matchId, userId);
    }

    @Transactional
    public Message createSystemMessage(Long matchId, Long senderId,
                                       Long receiverId, String content) {
        Message systemMsg = Message.builder()
                .matchId(matchId)
                .senderId(senderId)
                .receiverId(receiverId)
                .content(content)
                .messageType(Message.MessageType.SYSTEM)
                .isRead(false)
                .build();

        return messageRepository.save(systemMsg);
    }
}