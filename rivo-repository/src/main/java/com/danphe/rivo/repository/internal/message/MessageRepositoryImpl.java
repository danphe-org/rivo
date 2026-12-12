package com.danphe.rivo.repository.internal.message;

import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.common.message.ChatMessagePageDomain;
import com.danphe.rivo.common.message.MessageConversationDomain;
import com.danphe.rivo.common.message.MessageConversationPageDomain;
import com.danphe.rivo.common.message.MessageMatchDomain;
import com.danphe.rivo.repository.api.MessageRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class MessageRepositoryImpl implements MessageRepository {
  private final MessageMapper mapper;

  public MessageRepositoryImpl(MessageMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public MessageConversationPageDomain findConversations(
      String actorId, LocalDateTime beforeAt, String beforeId, int limit) {
    List<MessageConversationDomain> rows =
        mapper.findConversations(actorId, beforeAt, beforeId, limit + 1);
    boolean hasMore = rows.size() > limit;
    if (hasMore) rows = rows.subList(0, limit);
    return new MessageConversationPageDomain(rows, hasMore);
  }

  @Override
  public Optional<MessageMatchDomain> findMatch(String matchId, String actorId) {
    return Optional.ofNullable(mapper.findMatch(matchId, actorId));
  }

  @Override
  public ChatMessagePageDomain searchMessages(
      String matchId,
      String actorId,
      LocalDateTime beforeAt,
      String beforeId,
      LocalDateTime afterAt,
      String afterId,
      int limit) {
    List<ChatMessageDomain> rows = mapper.searchMessages(
        matchId, actorId, beforeAt, beforeId, afterAt, afterId, limit + 1);
    boolean hasMore = rows.size() > limit;
    if (hasMore) rows = rows.subList(0, limit);
    return new ChatMessagePageDomain(rows, hasMore);
  }

  @Override
  public void insertMessage(ChatMessageDomain message) {
    mapper.insertMessage(message);
  }
}
