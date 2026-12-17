package com.danphe.rivo.web.client.message;

import com.danphe.rivo.common.message.MessageConversationDomain;
import java.time.LocalDateTime;

public record MessageConversationResponse(
    String matchId,
    String matchRequestId,
    String otherPlayerName,
    String otherPlayerAvatarId,
    String game,
    LocalDateTime matchedOn,
    LocalDateTime activityAt,
    String lastMessage,
    LocalDateTime lastMessageAt
) {
  public static MessageConversationResponse from(MessageConversationDomain conversation) {
    return new MessageConversationResponse(
        conversation.getMatchId(),
        conversation.getMatchRequestId(),
        conversation.getOtherPlayerName(),
        conversation.getOtherPlayerAvatarId(),
        conversation.getGame(),
        conversation.getMatchedOn(),
        conversation.getActivityAt(),
        conversation.getLastMessage(),
        conversation.getLastMessageAt());
  }
}
