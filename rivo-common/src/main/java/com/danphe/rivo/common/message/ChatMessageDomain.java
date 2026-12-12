package com.danphe.rivo.common.message;

import com.danphe.rivo.common.library.base.service.api.AbstractDomain;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessageDomain extends AbstractDomain {
  private String matchId;
  private String senderId;
  private String senderName;
  private String receiverId;
  private String receiverName;
  private String content;
}
