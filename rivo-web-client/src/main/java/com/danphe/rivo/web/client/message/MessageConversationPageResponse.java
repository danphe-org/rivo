package com.danphe.rivo.web.client.message;

import com.danphe.rivo.common.message.MessageConversationDomain;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record MessageConversationPageResponse(
    List<MessageConversationResponse> data, boolean hasMore, Cursor nextBefore) {
  public record Cursor(LocalDateTime at, UUID id) {}

  public static MessageConversationPageResponse from(
      List<MessageConversationDomain> conversations, boolean hasMore) {
    Cursor cursor = conversations.stream()
        .min(java.util.Comparator.comparing(MessageConversationDomain::getActivityAt)
            .thenComparing(MessageConversationDomain::getMatchId))
        .map(item -> new Cursor(item.getActivityAt(), UUID.fromString(item.getMatchId())))
        .orElse(null);
    return new MessageConversationPageResponse(
        conversations.stream().map(MessageConversationResponse::from).toList(), hasMore, cursor);
  }
}
