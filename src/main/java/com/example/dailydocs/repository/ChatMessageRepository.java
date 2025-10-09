package com.example.dailydocs.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.dailydocs.entity.ChatMessageEntity;

public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity,Long> {

    List<ChatMessageEntity> findByFromUserIdAndToUserIdOrToUserIdAndFromUserIdOrderByTimestamp(
        String fromUserId, String toUserId,
        String toUserId2, String fromUserId2
    );
    @Query("SELECT m FROM ChatMessageEntity m " + "WHERE m.fromUserId = :userId OR m.toUserId = :userId" +
    " ORDER BY m.timestamp DESC")
    List<ChatMessageEntity> findAllUserMessages(Long userId);

}
