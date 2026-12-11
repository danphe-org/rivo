package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;

public class ConfirmedMatchGetUseCase
    implements UseCase<ConfirmedMatchGetUseCase.Request, ConfirmedMatchDomain> {

  public record Request(String requestId, String actorId) {}

  private final OpponentMatchRepository opponents;
  private final PlayerSafetyRepository safety;

  public ConfirmedMatchGetUseCase(OpponentMatchRepository opponents, PlayerSafetyRepository safety) {
    this.opponents = opponents;
    this.safety = safety;
  }

  @Override
  public ConfirmedMatchDomain execute(Request input) {
    return validate(input);
  }

  private ConfirmedMatchDomain validate(Request input) {
    ConfirmedMatchDomain match = opponents.findMatch(input.requestId())
        .orElseThrow(() -> new NotFoundException("Confirmed match not found"));
    if (!input.actorId().equals(match.getRequesterId()) && !input.actorId().equals(match.getOpponentId())) {
      throw new ForbiddenException("Only the participants can view this confirmed match");
    }
    if (safety.hasBlockBetween(match.getRequesterId(), match.getOpponentId())) {
      throw new NotFoundException("Confirmed match not found");
    }
    return match;
  }
}
