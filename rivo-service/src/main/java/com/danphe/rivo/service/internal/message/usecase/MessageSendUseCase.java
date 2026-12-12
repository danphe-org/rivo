package com.danphe.rivo.service.internal.message.usecase;

import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.common.message.MessageMatchDomain;
import com.danphe.rivo.repository.api.MessageRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;
import java.time.LocalDateTime;
import java.util.UUID;

public class MessageSendUseCase implements UseCase<MessageSendUseCase.Request, ChatMessageDomain> {

  public record Request(String matchId, String actorId, String content) {}

  private final MessageRepository messages;
  private final PlayerSafetyRepository safety;

  public MessageSendUseCase(MessageRepository messages, PlayerSafetyRepository safety) {
    this.messages = messages;
    this.safety = safety;
  }

  @Override
  public ChatMessageDomain execute(Request request) {
    MessageMatchDomain match = messages.findMatch(request.matchId(), request.actorId())
        .orElseThrow(() -> new NotFoundException("Confirmed match not found"));
    String otherPlayerId = request.actorId().equals(match.getRequesterId())
        ? match.getOpponentId()
        : match.getRequesterId();
    String senderName = request.actorId().equals(match.getRequesterId())
        ? match.getRequesterName()
        : match.getOpponentName();
    String receiverName = request.actorId().equals(match.getRequesterId())
        ? match.getOpponentName()
        : match.getRequesterName();
    safety.lockPair(request.actorId(), otherPlayerId);
    if (safety.hasBlockBetween(match.getRequesterId(), match.getOpponentId())) {
      throw new NotFoundException("Conversation not found");
    }

    ChatMessageDomain message = new ChatMessageDomain();
    message.setId(UUID.randomUUID().toString());
    message.setMatchId(request.matchId());
    message.setSenderId(request.actorId());
    message.setSenderName(senderName);
    message.setReceiverId(otherPlayerId);
    message.setReceiverName(receiverName);
    message.setContent(request.content().trim());
    message.setCreatedOn(LocalDateTime.now());
    message.setCreatedBy(request.actorId());
    messages.insertMessage(message);
    return message;
  }
}
