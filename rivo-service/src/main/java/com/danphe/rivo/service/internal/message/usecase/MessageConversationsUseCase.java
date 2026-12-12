package com.danphe.rivo.service.internal.message.usecase;

import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.message.MessageConversationDomain;
import com.danphe.rivo.common.message.MessageConversationPageDomain;
import java.time.LocalDateTime;
import com.danphe.rivo.repository.api.MessageRepository;

public class MessageConversationsUseCase
    implements UseCase<MessageConversationsUseCase.Request, MessageConversationPageDomain> {

  public record Request(String actorId, LocalDateTime beforeAt, String beforeId, int limit) {}

  private final MessageRepository messages;

  public MessageConversationsUseCase(MessageRepository messages) {
    this.messages = messages;
  }

  @Override
  public MessageConversationPageDomain execute(Request request) {
    return messages.findConversations(
        request.actorId(), request.beforeAt(), request.beforeId(), request.limit());
  }
}
