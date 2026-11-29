package com.danphe.rivo.web.client.matchrequest;

import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import java.time.LocalDateTime;

public record ConfirmedMatchDto(
    String id,
    String matchRequestId,
    String acceptedResponseId,
    String requesterId,
    String opponentId,
    LocalDateTime createdOn
) {
  public static ConfirmedMatchDto from(ConfirmedMatchDomain match) {
    return new ConfirmedMatchDto(match.getId(), match.getMatchRequestId(), match.getAcceptedResponseId(),
        match.getRequesterId(), match.getOpponentId(), match.getCreatedOn());
  }
}
