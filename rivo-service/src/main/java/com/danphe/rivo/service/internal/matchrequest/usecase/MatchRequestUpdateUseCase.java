package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.abstracts.AbstractUpdateUseCase;
import com.danphe.rivo.common.library.base.dao.api.AbstractDao;
import com.danphe.rivo.common.library.base.dao.entity.EntityConverter;
import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.matchrequest.CostSharingRule;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestStatus;
import com.danphe.rivo.common.matchrequest.MatchRequestType;
import com.danphe.rivo.common.modules.SystemModules;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import com.danphe.rivo.service.internal.matchrequest.validator.MatchRequestCatalogValidator;
import java.time.LocalDateTime;

public class MatchRequestUpdateUseCase
    extends AbstractUpdateUseCase<MatchRequestDomain, MatchRequestDomain> {

  private final MatchRequestRepository repository;
  private final MatchRequestCatalogValidator catalogValidator;
  private final OpponentMatchRepository opponents;
  private final UserDomain actor;
  private MatchRequestDomain existing;

  public MatchRequestUpdateUseCase(
      EntityConverter converter,
      AbstractDao auditDao,
      MatchRequestRepository repository,
      MatchRequestCatalogValidator catalogValidator,
      OpponentMatchRepository opponents,
      UserDomain actor) {
    super(converter, auditDao, repository);
    this.repository = repository;
    this.catalogValidator = catalogValidator;
    this.opponents = opponents;
    this.actor = actor;
  }

  @Override
  protected void validate(MatchRequestDomain req) {
    this.existing = repository.findByIdForUpdate(req.getId())
        .filter(r -> !r.isDeleted())
        .orElseThrow(() -> new NotFoundException("Match request not found with id: " + req.getId()));

    if (actor != null) {
      if (existing.getRequestedBy() == null || !existing.getRequestedBy().equalsIgnoreCase(actor.getId())) {
        throw new ForbiddenException("Access denied: You can only update match requests you have created");
      }
    }

    MatchRequestType existingType = MatchRequestType.fromString(existing.getRequestType());
    MatchRequestType updatedType = req.getRequestType() == null
        ? existingType : MatchRequestType.fromString(req.getRequestType());
    validateOpponentTransition(req, existingType, updatedType);
    CostSharingRule currentRule = existing.getCostSharingRule();
    CostSharingRule updatedRule = req.getCostSharingRule() == null ? currentRule : req.getCostSharingRule();
    if (existing.isCostSharingLocked() && updatedRule != currentRule) {
      throw new AppException("The cost sharing rule cannot change after a challenge is accepted");
    }
    MatchRequestCostSharingValidator.validate(updatedRule, updatedType);
    LocalDateTime updatedTime = req.getTime() == null ? existing.getTime() : req.getTime();
    boolean rescheduled = req.getTime() != null && !req.getTime().equals(existing.getTime());
    if (updatedType == MatchRequestType.OPPONENT && (existingType != updatedType || rescheduled)) {
      MatchRequestScheduleValidator.validateChallengeTime(updatedTime);
    }
    MatchRequestScheduleValidator.validateDuration(req.getDurationMinutes(), updatedTime);

    String categoryToValidate = req.getCategory() != null ? req.getCategory() : existing.getCategory();
    String gameToValidate = req.getGame() != null ? req.getGame() : existing.getGame();

    if (catalogValidator != null && (req.getCategory() != null || req.getGame() != null)) {
      MatchRequestCatalogValidator.ValidatedResult validated =
          catalogValidator.validate(categoryToValidate, gameToValidate);
      req.setCategory(validated.category());
      req.setGame(validated.game());
    }
  }

  private void validateOpponentTransition(
      MatchRequestDomain req, MatchRequestType existingType, MatchRequestType updatedType) {
    MatchRequestStatus existingStatus = existing.getMatchRequestStatus();
    MatchRequestStatus updatedStatus = req.getStatus() == null ? existingStatus : req.getMatchRequestStatus();
    if (updatedType == MatchRequestType.OPPONENT && updatedStatus == MatchRequestStatus.MATCHED
        && (updatedType != existingType || updatedStatus != existingStatus)) {
      throw new AppException("Accept a challenge response to mark an opponent request as matched");
    }
    if (existingType == MatchRequestType.OPPONENT
        && (updatedType != existingType || updatedStatus == MatchRequestStatus.OPEN)
        && opponents.findMatch(req.getId()).isPresent()) {
      throw new AppException("A confirmed opponent request cannot be reopened or change type");
    }
  }

  @Override
  protected MatchRequestDomain getOldDomain(MatchRequestDomain domain) {
    return existing;
  }

  @Override
  protected void preProcessing(MatchRequestDomain domain, MatchRequestDomain oldDomain) {
    domain.setRequestedBy(oldDomain.getRequestedBy());
    domain.setCreatedBy(oldDomain.getCreatedBy());
    domain.setCreatedOn(oldDomain.getCreatedOn());
    domain.setCostSharingLocked(oldDomain.isCostSharingLocked());
    if (domain.getCostSharingRule() == null) {
      domain.setCostSharingRule(oldDomain.getCostSharingRule());
    }
    if (actor != null) {
      domain.setLastModifiedBy(actor.getId());
    }
    domain.setLastModifiedOn(LocalDateTime.now());

    if (domain.getGame() == null) {
      domain.setGame(oldDomain.getGame());
    } else {
      domain.setGame(domain.getGame().trim());
    }
    if (domain.getCategory() == null) {
      domain.setCategory(oldDomain.getCategory());
    } else {
      domain.setCategory(domain.getCategory().trim());
    }
    if (domain.getRequestType() == null) {
      domain.setRequestType(oldDomain.getRequestType());
    } else {
      domain.setRequestType(MatchRequestType.fromString(domain.getRequestType()).name());
    }
    if (domain.getStatus() == null) {
      domain.setStatus(oldDomain.getStatus());
    } else {
      domain.setStatus(MatchRequestStatus.fromString(domain.getStatus()).name());
    }
    if (domain.getMessage() == null) {
      domain.setMessage(oldDomain.getMessage());
    } else {
      domain.setMessage(domain.getMessage().trim());
    }
    if (domain.getLocation() == null) {
      domain.setLocation(oldDomain.getLocation());
    } else {
      domain.setLocation(domain.getLocation().trim());
    }
    if (MatchRequestType.TEAMMATE.name().equalsIgnoreCase(domain.getRequestType())) {
      if (domain.getPlayersNeeded() == null || domain.getPlayersNeeded() <= 0) {
        domain.setPlayersNeeded(oldDomain.getPlayersNeeded() != null && oldDomain.getPlayersNeeded() > 0 ? oldDomain.getPlayersNeeded() : 1);
      }
    } else {
      domain.setPlayersNeeded(null);
    }
    if (domain.getTime() == null) {
      domain.setTime(oldDomain.getTime());
    }
    if (domain.getDurationMinutes() == null) {
      domain.setDurationMinutes(oldDomain.getDurationMinutes());
    } else if (domain.getDurationMinutes() == 0) {
      domain.setDurationMinutes(null);
    }
  }

  @Override
  protected String getEntity() {
    return SystemModules.MATCH_REQUEST.getEntity();
  }

  @Override
  protected MatchRequestDomain prepareResponse(MatchRequestDomain domain) {
    return repository.findById(domain.getId()).orElse(domain);
  }
}
