package com.danphe.rivo.repository.internal.matchrequest;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import com.danphe.rivo.common.matchrequest.ConfirmedMatchDomain;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class OpponentMatchRepositoryImpl implements OpponentMatchRepository {
  private final OpponentMatchMapper mapper;

  public OpponentMatchRepositoryImpl(OpponentMatchMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public Optional<MatchRequestResponseDomain> findResponseById(String requestId, String responseId) {
    return Optional.ofNullable(mapper.findResponseById(requestId, responseId));
  }

  @Override
  public Optional<MatchRequestResponseDomain> findResponseByUser(String requestId, String responderId) {
    return Optional.ofNullable(mapper.findResponseByUser(requestId, responderId));
  }

  @Override
  public Page<MatchRequestResponseDomain> searchResponses(String requestId, String viewerId, AbstractFilter filter) {
    List<MatchRequestResponseDomain> responses = mapper.searchResponses(requestId, viewerId, filter);
    return new Page<>(mapper.countResponses(requestId, viewerId), filter.getPageSize(), filter.getPageNumber(), responses);
  }

  @Override
  public void insertResponse(MatchRequestResponseDomain response) {
    mapper.insertResponse(response);
  }

  @Override
  public Optional<ConfirmedMatchDomain> findMatch(String requestId) {
    return Optional.ofNullable(mapper.findMatch(requestId));
  }

  @Override
  public Optional<String> findConsentingOpponentPhone(String requestId, String requesterId) {
    return Optional.ofNullable(mapper.findConsentingOpponentPhone(requestId, requesterId));
  }

  @Override
  public void insertMatch(ConfirmedMatchDomain match) {
    mapper.insertMatch(match);
  }
}
