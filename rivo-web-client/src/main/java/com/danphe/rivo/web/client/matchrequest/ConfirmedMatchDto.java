package com.danphe.rivo.web.client.matchrequest;

import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.common.matchrequest.CostSharingRule;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

public record ConfirmedMatchDto(
    String id,
    String matchRequestId,
    String acceptedResponseId,
    String requesterId,
    String opponentId,
    @JsonInclude(JsonInclude.Include.NON_NULL) CostSharingRule costSharingRule,
    LocalDateTime createdOn
) {
  public static ConfirmedMatchDto from(ConfirmedMatchDomain match) {
    return new ConfirmedMatchDto(match.getId(), match.getMatchRequestId(), match.getAcceptedResponseId(),
        match.getRequesterId(), match.getOpponentId(), match.getCostSharingRule(), match.getCreatedOn());
  }
}
