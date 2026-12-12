package com.danphe.rivo.service.internal.message;

import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.common.message.ChatMessagePageDomain;
import com.danphe.rivo.common.message.MessageConversationDomain;
import com.danphe.rivo.common.message.MessageConversationPageDomain;
import java.time.LocalDateTime;
import com.danphe.rivo.repository.api.MessageRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;
import com.danphe.rivo.service.api.MessageService;
import com.danphe.rivo.service.internal.message.usecase.MessageConversationsUseCase;
import com.danphe.rivo.service.internal.message.usecase.MessageSearchUseCase;
import com.danphe.rivo.service.internal.message.usecase.MessageSendUseCase;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageServiceImpl implements MessageService {
  private final MessageRepository messages;
  private final PlayerSafetyRepository safety;

  public MessageServiceImpl(MessageRepository messages, PlayerSafetyRepository safety) {
    this.messages = messages;
    this.safety = safety;
  }

  @Override
  @Transactional(readOnly = true)
  public MessageConversationPageDomain findConversations(
      String actorId, LocalDateTime beforeAt, String beforeId, int limit) {
    return new MessageConversationsUseCase(messages)
        .execute(new MessageConversationsUseCase.Request(actorId, beforeAt, beforeId, limit));
  }

  @Override
  @Transactional(readOnly = true)
  public ChatMessagePageDomain searchMessages(
      String matchId, String actorId, LocalDateTime beforeAt, String beforeId,
      LocalDateTime afterAt, String afterId, int limit) {
    return new MessageSearchUseCase(messages, safety)
        .execute(new MessageSearchUseCase.Request(
            matchId, actorId, beforeAt, beforeId, afterAt, afterId, limit));
  }

  @Override
  @Transactional
  public ChatMessageDomain sendMessage(String matchId, String actorId, String content) {
    return new MessageSendUseCase(messages, safety)
        .execute(new MessageSendUseCase.Request(matchId, actorId, content));
  }
}
