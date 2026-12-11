package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;
import java.time.LocalDateTime;

public class MatchRequestGetUseCase implements UseCase<String, MatchRequestDomain> {

  private final MatchRequestRepository repository;
  private final UserDomain actor;
  private final PlayerSafetyRepository safety;
  private final OpponentMatchRepository opponents;

  public MatchRequestGetUseCase(MatchRequestRepository repository, UserDomain actor,
      PlayerSafetyRepository safety, OpponentMatchRepository opponents) {
    this.repository = repository;
    this.actor = actor;
    this.safety = safety;
    this.opponents = opponents;
  }

  @Override
  public MatchRequestDomain execute(String id) {
    validate(id);
    MatchRequestDomain domain = repository.findById(id)
        .filter(r -> !r.isDeleted())
        .orElseThrow(() -> new NotFoundException("Match request not found with id: " + id));

    if (actor != null && actor.isAdmin()) {
      return domain;
    }

    if (actor != null && domain.getRequestedBy() != null
        && safety.hasBlockBetween(actor.getId(), domain.getRequestedBy())) {
      throw new NotFoundException("This match post is unavailable");
    }

    if (isPast(domain)) {
      boolean isOwner = actor != null
          && actor.getId() != null
          && domain.getRequestedBy() != null
          && domain.getRequestedBy().equalsIgnoreCase(actor.getId());
      if (!isOwner && !isConfirmedOpponent(domain)) {
        throw new ForbiddenException("This past match post is unavailable");
      }
    }

    return domain;
  }

  private void validate(String id) {
    if (id == null || id.isBlank()) {
      throw new AppException("Match request id is required");
    }
  }

  private boolean isConfirmedOpponent(MatchRequestDomain domain) {
    return actor != null && domain.isActive() && "MATCHED".equals(domain.getStatus())
        && opponents.findMatch(domain.getId())
            .filter(match -> actor.getId().equals(match.getOpponentId()))
            .isPresent();
  }

  private boolean isPast(MatchRequestDomain domain) {
    return domain.getTime() != null && domain.getTime().isBefore(LocalDateTime.now());
  }
}
