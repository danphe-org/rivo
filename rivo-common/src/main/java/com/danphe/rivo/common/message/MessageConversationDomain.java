package com.danphe.rivo.common.message;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageConversationDomain {
  private String matchId;
  private String matchRequestId;
  private String otherPlayerName;
  private String otherPlayerAvatarId;
  private String game;
  private LocalDateTime matchedOn;
  private LocalDateTime activityAt;
  private String lastMessage;
  private LocalDateTime lastMessageAt;
}
