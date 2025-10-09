package com.example.dailydocs.entity.DTO;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ChatMessage {

    private String fromUserId;
    private String toUserId;
    private String content;
    private Long timestamp;
    
}
