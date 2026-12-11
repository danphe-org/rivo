package com.danphe.rivo.repository.internal.oauth;

import com.danphe.rivo.repository.api.MobileOAuthTicketRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class MobileOAuthTicketRepositoryImpl implements MobileOAuthTicketRepository {

  private final MobileOAuthTicketMapper mapper;

  public MobileOAuthTicketRepositoryImpl(MobileOAuthTicketMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public void deleteExpired(long nowEpochMillis) {
    mapper.deleteExpired(nowEpochMillis);
  }

  @Override
  public void insert(
      String tokenHash,
      String userId,
      String codeChallenge,
      long expiresAtEpochMillis) {
    mapper.insert(tokenHash, userId, codeChallenge, expiresAtEpochMillis);
  }

  @Override
  public Optional<String> consume(String tokenHash, String codeChallenge, long nowEpochMillis) {
    return Optional.ofNullable(mapper.consume(tokenHash, codeChallenge, nowEpochMillis));
  }
}
