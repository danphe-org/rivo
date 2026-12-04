package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.library.util.string.StringUtils;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import com.danphe.rivo.common.notification.NotificationDomain;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.NotificationRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import java.util.Optional;

public class OpponentResponseAddUseCase
    implements UseCase<OpponentResponseAddUseCase.Request, MatchRequestResponseDomain> {

  public record Request(String requestId, String actorId) {}

  private record ValidatedResponse(String ownerId, Optional<MatchRequestResponseDomain> existing) {}

  private final MatchRequestRepository requests;
  private final OpponentMatchRepository opponents;
  private final NotificationRepository notifications;

  public OpponentResponseAddUseCase(
      MatchRequestRepository requests, OpponentMatchRepository opponents,
      NotificationRepository notifications) {
    this.requests = requests;
    this.opponents = opponents;
    this.notifications = notifications;
  }

  @Override
  public MatchRequestResponseDomain execute(Request input) {
    ValidatedResponse validated = validate(input);
    Optional<MatchRequestResponseDomain> existing = validated.existing();
    if (existing.isPresent()) {
      return existing.get();
    }

    MatchRequestResponseDomain response = new MatchRequestResponseDomain();
    response.setId(StringUtils.generateUUID());
    response.setMatchRequestId(input.requestId());
    response.setResponderId(input.actorId());
    response.setCreatedBy(input.actorId());
    opponents.insertResponse(response);
    MatchRequestResponseDomain created =
        opponents.findResponseById(input.requestId(), response.getId()).orElseThrow();
    notifyOwner(validated.ownerId(), created);
    return created;
  }

  private ValidatedResponse validate(Request input) {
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
    return new ValidatedResponse(request.getRequestedBy(), existing);
  }

  private void notifyOwner(String ownerId, MatchRequestResponseDomain response) {
    NotificationDomain notification = new NotificationDomain();
    notification.setId(StringUtils.generateUUID());
    notification.setClientUserId(ownerId);
    notification.setTitle("New match join request");
    notification.setBody(response.getResponderName() + " requested to join your match.");
    notification.setReferenceId(response.getMatchRequestId());
    notification.setReferenceType("MATCH_REQUEST");
    notification.setCreatedBy(response.getResponderId());
    notifications.insert(notification);
  }
}
