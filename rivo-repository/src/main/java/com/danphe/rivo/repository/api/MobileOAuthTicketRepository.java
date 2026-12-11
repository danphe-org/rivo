package com.danphe.rivo.repository.api;

import java.util.Optional;

public interface MobileOAuthTicketRepository {
  void deleteExpired(long nowEpochMillis);

  void insert(
      String tokenHash,
      String userId,
      String codeChallenge,
      long expiresAtEpochMillis);

  Optional<String> consume(String tokenHash, String codeChallenge, long nowEpochMillis);
}
