package com.example.dailydocs.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dailydocs.entity.ChatMessageEntity;
import com.example.dailydocs.entity.DTO.ConversationDTO;
import com.example.dailydocs.repository.ChatMessageRepository;
import com.example.dailydocs.service.ChatService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/chat")
public class ChatHistoryController {

    @Autowired
    ChatMessageRepository chatMessageRepository;

    @Autowired
    ChatService chatService;

    @GetMapping("/history/{user1}/{user2}")
    public List<ChatMessageEntity> getConversacion(@PathVariable String user1,@PathVariable String user2){
        return chatMessageRepository.findByFromUserIdAndToUserIdOrToUserIdAndFromUserIdOrderByTimestamp(user1, user2, user1, user2);
    }

    @GetMapping("/conversations/{userId}")
    public ResponseEntity<List<ConversationDTO>> getUserConversations(@PathVariable Long userId) {
        return ResponseEntity.ok(chatService.getUSerConversations(userId));
    }
    
    
}
