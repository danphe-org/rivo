package com.danphe.rivo.web.client.message;

import com.danphe.rivo.common.message.ChatMessageDomain;
import java.time.LocalDateTime;

public record ChatMessageResponse(
    String id,
    String matchId,
    String senderId,
    String senderName,
    String receiverId,
    String receiverName,
    String content,
    LocalDateTime createdOn
) {
  public static ChatMessageResponse from(ChatMessageDomain message) {
    return new ChatMessageResponse(
        message.getId(),
        message.getMatchId(),
        message.getSenderId(),
        message.getSenderName(),
        message.getReceiverId(),
        message.getReceiverName(),
        message.getContent(),
        message.getCreatedOn());
  }
}
