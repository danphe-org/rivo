package com.danphe.rivo.repository.api;

import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.common.message.ChatMessagePageDomain;
import com.danphe.rivo.common.message.MessageConversationDomain;
import com.danphe.rivo.common.message.MessageConversationPageDomain;
import com.danphe.rivo.common.message.MessageMatchDomain;
import java.time.LocalDateTime;
import java.util.Optional;

public interface MessageRepository {
  MessageConversationPageDomain findConversations(
      String actorId, LocalDateTime beforeAt, String beforeId, int limit);

  Optional<MessageMatchDomain> findMatch(String matchId, String actorId);

  ChatMessagePageDomain searchMessages(
      String matchId,
      String actorId,
      LocalDateTime beforeAt,
      String beforeId,
      LocalDateTime afterAt,
      String afterId,
      int limit);

  void insertMessage(ChatMessageDomain message);
}
