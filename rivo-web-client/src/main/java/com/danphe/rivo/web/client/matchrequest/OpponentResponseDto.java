package com.danphe.rivo.web.client.matchrequest;

import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import java.time.LocalDateTime;

public record OpponentResponseDto(
    String id,
    String matchRequestId,
    String responderId,
    String responderName,
    LocalDateTime createdOn
) {
  public static OpponentResponseDto from(MatchRequestResponseDomain response) {
    return new OpponentResponseDto(response.getId(), response.getMatchRequestId(),
        response.getResponderId(), response.getResponderName(), response.getCreatedOn());
  }
}
