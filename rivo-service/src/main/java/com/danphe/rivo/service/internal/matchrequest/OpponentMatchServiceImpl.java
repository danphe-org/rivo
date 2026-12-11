package com.danphe.rivo.service.internal.matchrequest;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import com.danphe.rivo.repository.api.MatchRequestRepository;
import com.danphe.rivo.repository.api.NotificationRepository;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import com.danphe.rivo.repository.api.PlayerSafetyRepository;
import com.danphe.rivo.service.api.OpponentMatchService;
import com.danphe.rivo.service.internal.matchrequest.usecase.ConfirmedMatchGetUseCase;
import com.danphe.rivo.service.internal.matchrequest.usecase.ConfirmedMatchWhatsAppUseCase;
import com.danphe.rivo.service.internal.matchrequest.usecase.OpponentResponseAcceptUseCase;
import com.danphe.rivo.service.internal.matchrequest.usecase.OpponentResponseAddUseCase;
import com.danphe.rivo.service.internal.matchrequest.usecase.OpponentResponseSearchUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpponentMatchServiceImpl implements OpponentMatchService {
  private final MatchRequestRepository requests;
  private final OpponentMatchRepository opponents;
  private final NotificationRepository notifications;
  private final PlayerSafetyRepository safety;

  public OpponentMatchServiceImpl(
      MatchRequestRepository requests, OpponentMatchRepository opponents,
      NotificationRepository notifications, PlayerSafetyRepository safety) {
    this.requests = requests;
    this.opponents = opponents;
    this.notifications = notifications;
    this.safety = safety;
  }

  @Override
  @Transactional
  public MatchRequestResponseDomain respond(String requestId, String actorId) {
    return new OpponentResponseAddUseCase(requests, opponents, notifications, safety)
        .execute(new OpponentResponseAddUseCase.Request(requestId, actorId));
  }

  @Override
  @Transactional(readOnly = true)
  public Page<MatchRequestResponseDomain> searchResponses(String requestId, String actorId, AbstractFilter filter) {
    return new OpponentResponseSearchUseCase(requests, opponents)
        .execute(new OpponentResponseSearchUseCase.Request(requestId, actorId, filter));
  }

  @Override
  @Transactional
  public ConfirmedMatchDomain accept(String requestId, String responseId, String actorId) {
    return new OpponentResponseAcceptUseCase(requests, opponents, safety)
        .execute(new OpponentResponseAcceptUseCase.Request(requestId, responseId, actorId));
  }

  @Override
  public WhatsAppHandoff getWhatsAppHandoff(String requestId, String actorId, boolean includeLink) {
    return new ConfirmedMatchWhatsAppUseCase(opponents)
        .execute(new ConfirmedMatchWhatsAppUseCase.Request(requestId, actorId, includeLink));
  }

  @Override
  public ConfirmedMatchDomain getMatch(String requestId, String actorId) {
    return new ConfirmedMatchGetUseCase(opponents, safety)
        .execute(new ConfirmedMatchGetUseCase.Request(requestId, actorId));
  }
}
