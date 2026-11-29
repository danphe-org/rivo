package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.library.util.string.StringUtils;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import java.util.Optional;

public class OpponentResponseAddUseCase
    implements UseCase<OpponentResponseAddUseCase.Request, MatchRequestResponseDomain> {

  public record Request(String requestId, String actorId) {}

  private final MatchRequestRepository requests;
  private final OpponentMatchRepository opponents;

  public OpponentResponseAddUseCase(MatchRequestRepository requests, OpponentMatchRepository opponents) {
    this.requests = requests;
    this.opponents = opponents;
  }

  @Override
  public MatchRequestResponseDomain execute(Request input) {
    Optional<MatchRequestResponseDomain> existing = validate(input);
    if (existing.isPresent()) {
      return existing.get();
    }

    MatchRequestResponseDomain response = new MatchRequestResponseDomain();
    response.setId(StringUtils.generateUUID());
    response.setMatchRequestId(input.requestId());
    response.setResponderId(input.actorId());
    response.setCreatedBy(input.actorId());
    opponents.insertResponse(response);
    return opponents.findResponseById(input.requestId(), response.getId()).orElseThrow();
  }

  private Optional<MatchRequestResponseDomain> validate(Request input) {
    MatchRequestDomain request =
        OpponentRequestRules.requireOpponentRequest(requests.findByIdForUpdate(input.requestId()));
    if (input.actorId().equals(request.getRequestedBy())) {
      throw new ForbiddenException("You cannot respond to your own opponent request");
    }

    Optional<MatchRequestResponseDomain> existing =
        opponents.findResponseByUser(input.requestId(), input.actorId());
    if (existing.isEmpty()) {
      OpponentRequestRules.requireOpen(request);
    }
    return existing;
  }
}
