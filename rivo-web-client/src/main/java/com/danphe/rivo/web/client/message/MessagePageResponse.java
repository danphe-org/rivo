package com.danphe.rivo.web.client.message;

import com.danphe.rivo.common.message.ChatMessageDomain;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record MessagePageResponse(List<ChatMessageResponse> data, boolean hasMore, Cursor nextBefore) {
  public record Cursor(LocalDateTime at, UUID id) {}

  public static MessagePageResponse from(List<ChatMessageDomain> messages, boolean hasMore) {
    Cursor cursor = messages.stream()
        .min(java.util.Comparator.comparing(ChatMessageDomain::getCreatedOn)
            .thenComparing(ChatMessageDomain::getId))
        .map(message -> new Cursor(message.getCreatedOn(), UUID.fromString(message.getId())))
        .orElse(null);
    return new MessagePageResponse(messages.stream().map(ChatMessageResponse::from).toList(),
        hasMore, cursor);
  }
}
