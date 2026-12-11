package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;

public class OpponentResponseSearchUseCase
    implements UseCase<OpponentResponseSearchUseCase.Request, Page<MatchRequestResponseDomain>> {

  public record Request(String requestId, String actorId, AbstractFilter filter) {}

  private final MatchRequestRepository requests;
  private final OpponentMatchRepository opponents;

  public OpponentResponseSearchUseCase(MatchRequestRepository requests, OpponentMatchRepository opponents) {
    this.requests = requests;
    this.opponents = opponents;
  }

  @Override
  public Page<MatchRequestResponseDomain> execute(Request input) {
    validate(input);
    return opponents.searchResponses(input.requestId(), input.actorId(), input.filter());
  }

  private void validate(Request input) {
    MatchRequestDomain request =
        OpponentRequestRules.requireOpponentRequest(requests.findById(input.requestId()));
    OpponentRequestRules.requireOwner(request, input.actorId());
  }
}
