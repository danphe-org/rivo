package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.library.util.string.StringUtils;
import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;

public class OpponentResponseAcceptUseCase
    implements UseCase<OpponentResponseAcceptUseCase.Request, ConfirmedMatchDomain> {

  public record Request(String requestId, String responseId, String actorId) {}

  private final MatchRequestRepository requests;
  private final OpponentMatchRepository opponents;
  private final PlayerSafetyRepository safety;

  public OpponentResponseAcceptUseCase(MatchRequestRepository requests, OpponentMatchRepository opponents,
      PlayerSafetyRepository safety) {
    this.requests = requests;
    this.opponents = opponents;
    this.safety = safety;
  }

  @Override
  public ConfirmedMatchDomain execute(Request input) {
    ConfirmedMatchDomain match = validate(input);
    if (match.getId() != null) {
      return match;
    }

    match.setId(StringUtils.generateUUID());
    opponents.insertMatch(match);
    requests.markMatched(input.requestId(), input.actorId());
    return opponents.findMatch(input.requestId()).orElseThrow();
  }

  private ConfirmedMatchDomain validate(Request input) {
    MatchRequestDomain request =
        OpponentRequestRules.requireOpponentRequest(requests.findByIdForUpdate(input.requestId()));
    OpponentRequestRules.requireOwner(request, input.actorId());

    ConfirmedMatchDomain existing = opponents.findMatch(input.requestId()).orElse(null);
    if (existing != null) {
      if (!existing.getAcceptedResponseId().equals(input.responseId())) {
        throw new AppException("A different response has already been accepted");
      }
      requireAvailable(input.actorId(), existing.getOpponentId());
      return existing;
    }

    OpponentRequestRules.requireOpen(request);
    MatchRequestResponseDomain response = opponents.findResponseById(input.requestId(), input.responseId())
        .orElseThrow(() -> new NotFoundException("Challenge response not found"));
    requireAvailable(input.actorId(), response.getResponderId());

    ConfirmedMatchDomain match = new ConfirmedMatchDomain();
    match.setMatchRequestId(input.requestId());
    match.setAcceptedResponseId(response.getId());
    match.setRequesterId(request.getRequestedBy());
    match.setOpponentId(response.getResponderId());
    match.setCreatedBy(input.actorId());
    return match;
  }

  private void requireAvailable(String actorId, String opponentId) {
    safety.lockPair(actorId, opponentId);
    if (safety.hasBlockBetween(actorId, opponentId)) {
      throw new NotFoundException("This response is unavailable");
    }
  }
}
