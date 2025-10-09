package com.example.dailydocs.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.dailydocs.entity.ChatMessageEntity;
import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.entity.DTO.ChatMessage;
import com.example.dailydocs.entity.DTO.ConversationDTO;
import com.example.dailydocs.repository.ChatMessageRepository;
import com.example.dailydocs.repository.UsuarioRepository;


@Service
public class ChatService {

    @Autowired
    ChatMessageRepository chatMessageRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    public List<ConversationDTO> getUSerConversations(
        Long userId){

        List<ChatMessageEntity> messages = chatMessageRepository.findAllUserMessages(userId);

        Map<String, ChatMessageEntity> lastMessageByOther = new HashMap<>();

        for (ChatMessageEntity msg : messages){
            String otherId = msg.getFromUserId().equals(userId) ? msg.getToUserId() : msg.getFromUserId();

            //como viene ordenado DESC el primero es el ultimo mensaje
            if (!lastMessageByOther.containsKey(otherId)){
                lastMessageByOther.put(otherId,msg);
            }
        }

            List<ConversationDTO> conversations = new ArrayList<>();
        

            for (Map.Entry<String,ChatMessageEntity> entry : lastMessageByOther.entrySet()){
                String id = entry.getKey();
                ChatMessageEntity lastMsg = entry.getValue();

                Usuario user = usuarioRepository.findById(Integer.parseInt(id)).orElseThrow(() -> new RuntimeException("No hay un usuario"));

                conversations.add(new ConversationDTO(Long.parseLong(id), 
                user.getNombres() + " " + user.getApellidos(), 
                lastMsg.getContent(),
                lastMsg.getTimestamp()));

            }

            return conversations;
                
            }

}            
