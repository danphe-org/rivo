package com.danphe.rivo.common.message;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageMatchDomain {
  private String id;
  private String requesterId;
  private String opponentId;
  private String requesterName;
  private String opponentName;
}
