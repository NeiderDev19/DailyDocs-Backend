package com.example.dailydocs.entity.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConversationDTO {

    private Long otherUserId;
    private String otherUserName;
    private String lastMessage;
    private Long timestamp;
    
}
