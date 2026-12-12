package com.danphe.rivo.service.internal.message.usecase;

import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.common.message.ChatMessagePageDomain;
import com.danphe.rivo.common.message.MessageMatchDomain;
import com.danphe.rivo.repository.api.MessageRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;

public class MessageSearchUseCase
    implements UseCase<MessageSearchUseCase.Request, ChatMessagePageDomain> {

  public record Request(String matchId, String actorId,
      java.time.LocalDateTime beforeAt, String beforeId,
      java.time.LocalDateTime afterAt, String afterId, int limit) {}

  private final MessageRepository messages;
  private final PlayerSafetyRepository safety;

  public MessageSearchUseCase(MessageRepository messages, PlayerSafetyRepository safety) {
    this.messages = messages;
    this.safety = safety;
  }

  @Override
  public ChatMessagePageDomain execute(Request request) {
    MessageMatchDomain match = requireParticipant(request.matchId(), request.actorId());
    ensureNotBlocked(match);
    return messages.searchMessages(request.matchId(), request.actorId(),
        request.beforeAt(), request.beforeId(), request.afterAt(), request.afterId(), request.limit());
  }

  private MessageMatchDomain requireParticipant(String matchId, String actorId) {
    return messages.findMatch(matchId, actorId)
        .orElseThrow(() -> new NotFoundException("Confirmed match not found"));
  }

  private void ensureNotBlocked(MessageMatchDomain match) {
    if (safety.hasBlockBetween(match.getRequesterId(), match.getOpponentId())) {
      throw new NotFoundException("Conversation not found");
    }
  }
}
