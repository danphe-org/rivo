package com.danphe.rivo.service.api;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;

public interface OpponentMatchService {
  MatchRequestResponseDomain respond(String requestId, String actorId);

  Page<MatchRequestResponseDomain> searchResponses(String requestId, String actorId, AbstractFilter filter);

  ConfirmedMatchDomain accept(String requestId, String responseId, String actorId);

  ConfirmedMatchDomain getMatch(String requestId, String actorId);

  WhatsAppHandoff getWhatsAppHandoff(String requestId, String actorId, boolean includeLink);

  record WhatsAppHandoff(boolean available, String url) {}
}
