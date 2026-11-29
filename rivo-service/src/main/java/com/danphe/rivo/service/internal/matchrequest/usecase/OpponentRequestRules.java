package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestStatus;
import com.danphe.rivo.common.matchrequest.MatchRequestType;
import java.time.LocalDateTime;
import java.util.Optional;

final class OpponentRequestRules {
  private OpponentRequestRules() {}

  static MatchRequestDomain requireOpponentRequest(Optional<MatchRequestDomain> request) {
    MatchRequestDomain matchRequest = request.filter(r -> !r.isDeleted())
        .orElseThrow(() -> new NotFoundException("Match request not found"));
    if (matchRequest.getMatchRequestType() != MatchRequestType.OPPONENT) {
      throw new AppException("Only opponent requests support challenge responses");
    }
    return matchRequest;
  }

  static void requireOwner(MatchRequestDomain request, String actorId) {
    if (!actorId.equals(request.getRequestedBy())) {
      throw new ForbiddenException("Only the original poster can manage challenge responses");
    }
  }

  static void requireOpen(MatchRequestDomain request) {
    if (!request.isActive() || request.getMatchRequestStatus() != MatchRequestStatus.OPEN) {
      throw new AppException("The opponent request is no longer open");
    }
    if (request.getTime() != null && !request.getTime().isAfter(LocalDateTime.now())) {
      throw new AppException("The opponent request has already reached its scheduled time");
    }
  }
}
