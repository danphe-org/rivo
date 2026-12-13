package com.danphe.rivo.web.client.matchrequest;

import com.danphe.rivo.common.matchrequest.CostSharingRule;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MatchRequestResponseDto(
    String id,
    String requestedBy,
    String requestedByName,
    String requestType,
    String status,
    String game,
    String category,
    String message,
    LocalDateTime time,
    Integer durationMinutes,
    CostSharingRule costSharingRule,
    String location,
    Integer playersNeeded,
    boolean urgent,
    LocalDateTime createdOn,
    LocalDateTime modifiedOn,
    String createdBy,
    String modifiedBy,
    boolean active,
    boolean deleted
) {
  public static MatchRequestResponseDto from(MatchRequestDomain domain) {
    if (domain == null) return null;
    return new MatchRequestResponseDto(
        domain.getId(),
        domain.getRequestedBy(),
        domain.getRequestedByName(),
        domain.getRequestType(),
        domain.getStatus(),
        domain.getGame(),
        domain.getCategory(),
        domain.getMessage(),
        domain.getTime(),
        domain.getDurationMinutes(),
        domain.getCostSharingRule(),
        domain.getLocation(),
        domain.getPlayersNeeded(),
        domain.isUrgent(),
        domain.getCreatedOn(),
        domain.getLastModifiedOn(),
        domain.getCreatedBy(),
        domain.getLastModifiedBy(),
        domain.isActive(),
        domain.isDeleted()
    );
  }
}
