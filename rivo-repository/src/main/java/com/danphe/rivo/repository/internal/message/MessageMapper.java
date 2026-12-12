package com.danphe.rivo.repository.internal.message;

import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.common.message.MessageConversationDomain;
import com.danphe.rivo.common.message.MessageMatchDomain;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MessageMapper {
  List<MessageConversationDomain> findConversations(
      @Param("actorId") String actorId,
      @Param("beforeAt") LocalDateTime beforeAt,
      @Param("beforeId") String beforeId,
      @Param("limit") int limit);

  MessageMatchDomain findMatch(
      @Param("matchId") String matchId, @Param("actorId") String actorId);

  List<ChatMessageDomain> searchMessages(
      @Param("matchId") String matchId,
      @Param("actorId") String actorId,
      @Param("beforeAt") LocalDateTime beforeAt,
      @Param("beforeId") String beforeId,
      @Param("afterAt") LocalDateTime afterAt,
      @Param("afterId") String afterId,
      @Param("limit") int limit);

  int insertMessage(ChatMessageDomain message);
}
