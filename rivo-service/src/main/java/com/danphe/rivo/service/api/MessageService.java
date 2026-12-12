package com.danphe.rivo.service.api;

import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.common.message.ChatMessagePageDomain;
import com.danphe.rivo.common.message.MessageConversationDomain;
import com.danphe.rivo.common.message.MessageConversationPageDomain;
import java.time.LocalDateTime;
import java.util.List;

public interface MessageService {
  MessageConversationPageDomain findConversations(
      String actorId, LocalDateTime beforeAt, String beforeId, int limit);

  ChatMessagePageDomain searchMessages(
      String matchId, String actorId, LocalDateTime beforeAt, String beforeId,
      LocalDateTime afterAt, String afterId, int limit);

  ChatMessageDomain sendMessage(String matchId, String actorId, String content);
}
