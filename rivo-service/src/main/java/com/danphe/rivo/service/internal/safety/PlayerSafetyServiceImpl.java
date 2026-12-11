package com.danphe.rivo.service.internal.safety;

import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;
import com.danphe.rivo.service.api.PlayerSafetyService;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayerSafetyServiceImpl implements PlayerSafetyService {
  record ReportReceived(String id, Reason reason) {}

  private final MatchRequestRepository requests;
  private final OpponentMatchRepository opponents;
  private final PlayerSafetyRepository safety;
  private final ApplicationEventPublisher events;

  public PlayerSafetyServiceImpl(MatchRequestRepository requests, OpponentMatchRepository opponents,
      PlayerSafetyRepository safety, ApplicationEventPublisher events) {
    this.requests = requests;
    this.opponents = opponents;
    this.safety = safety;
    this.events = events;
  }

  @Override
  @Transactional
  public void report(String actorId, Target target, Reason reason, String details) {
    String reportedId = resolveOtherPlayer(actorId, target);
    String reportId = UUID.randomUUID().toString();
    var report = new PlayerSafetyRepository.Report(reportId, actorId, reportedId,
        target.matchRequestId(), reason.name(), details == null ? null : details.strip(),
        target.responseId() == null);
    if (safety.insertReport(report)) {
      events.publishEvent(new ReportReceived(reportId, reason));
    }
  }

  @Override
  @Transactional
  public void block(String actorId, Target target) {
    String blockedId = resolveOtherPlayer(actorId, target);
    safety.lockPair(actorId, blockedId);
    safety.block(actorId, blockedId);
  }

  @Override
  public List<BlockedPlayer> getBlocks(String actorId) {
    return safety.findBlocks(actorId).stream()
        .map(player -> new BlockedPlayer(player.id(), player.displayName()))
        .toList();
  }

  @Override
  @Transactional
  public void unblock(String actorId, String blockedId) {
    safety.lockPair(actorId, blockedId);
    safety.unblock(actorId, blockedId);
  }

  private String resolveOtherPlayer(String actorId, Target target) {
    var match = requests.findById(target.matchRequestId())
        .filter(request -> !request.isDeleted())
        .orElseThrow(() -> new NotFoundException("This match post is unavailable"));
    String ownerId = match.getRequestedBy();
    if (target.responseId() == null && !actorId.equals(ownerId)) {
      return ownerId;
    }
    if (target.responseId() != null && actorId.equals(ownerId)) {
      return opponents.findResponseById(target.matchRequestId(), target.responseId())
          .map(response -> response.getResponderId())
          .filter(responderId -> !actorId.equals(responderId))
          .orElseThrow(() -> new NotFoundException("This response is unavailable"));
    }
    throw new ForbiddenException("This player action is unavailable");
  }
}
