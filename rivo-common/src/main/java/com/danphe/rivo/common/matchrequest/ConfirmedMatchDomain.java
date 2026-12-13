package com.danphe.rivo.common.matchrequest;

import com.danphe.rivo.common.library.base.service.api.AbstractDomain;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfirmedMatchDomain extends AbstractDomain {
  private String matchRequestId;
  private String acceptedResponseId;
  private String requesterId;
  private String opponentId;
  private CostSharingRule costSharingRule;
}
