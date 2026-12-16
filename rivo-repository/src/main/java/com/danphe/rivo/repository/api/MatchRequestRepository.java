package com.danphe.rivo.repository.api;

import com.danphe.rivo.common.library.base.dao.api.AbstractDao;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestFilter;
import java.util.Optional;

public interface MatchRequestRepository extends AbstractDao<MatchRequestDomain, MatchRequestFilter> {
  Optional<MatchRequestDomain> findByIdForUpdate(String id);

  void markMatched(String id, String actorId);

  void lockDailyCreationSlot(String requestedBy);

  int countCreatedToday(String requestedBy);
}
