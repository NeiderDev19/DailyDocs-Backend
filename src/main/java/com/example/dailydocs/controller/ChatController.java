package com.example.dailydocs.controller;

import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.example.dailydocs.entity.ChatMessageEntity;
import com.example.dailydocs.entity.DTO.ChatMessage;
import com.example.dailydocs.repository.ChatMessageRepository;


@Controller
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Autowired
    ChatMessageRepository chatMessageRepository;

     // Endpoint donde clientes envían mensajes con stomp: /app/chat.private
    @MessageMapping("/chat.private")
    @SendTo("/topic/private")
    public void sendPrivateMessage(@Payload ChatMessage message) {
        // añade timestamp
        message.setTimestamp(System.currentTimeMillis());

        //Guardar en base de datos
        ChatMessageEntity entity =new ChatMessageEntity();
        entity.setFromUserId(message.getFromUserId());
        entity.setToUserId(message.getToUserId());
        entity.setContent(message.getContent());
        entity.setTimestamp(message.getTimestamp());
        
        chatMessageRepository.save(entity);

        // reenvía a topic del usuario destino: /topic/private.{userId}
        String destination = "/topic/private." + message.getToUserId();
        messagingTemplate.convertAndSend(destination, message);
    }


    
    
}
