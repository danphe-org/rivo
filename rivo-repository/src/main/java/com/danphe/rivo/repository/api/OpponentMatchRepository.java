package com.danphe.rivo.repository.api;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import java.util.Optional;

public interface OpponentMatchRepository {
  Optional<MatchRequestResponseDomain> findResponseById(String requestId, String responseId);

  Optional<MatchRequestResponseDomain> findResponseByUser(String requestId, String responderId);

  Page<MatchRequestResponseDomain> searchResponses(String requestId, String viewerId, AbstractFilter filter);

  void insertResponse(MatchRequestResponseDomain response);

  Optional<ConfirmedMatchDomain> findMatch(String requestId);

  Optional<String> findConsentingOpponentPhone(String requestId, String requesterId);

  void insertMatch(ConfirmedMatchDomain match);
}
