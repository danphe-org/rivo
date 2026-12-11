package com.danphe.rivo.repository.internal.oauth;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MobileOAuthTicketMapper {
  int deleteExpired(@Param("now") long nowEpochMillis);

  int insert(
      @Param("tokenHash") String tokenHash,
      @Param("userId") String userId,
      @Param("codeChallenge") String codeChallenge,
      @Param("expiresAt") long expiresAtEpochMillis);

  String consume(
      @Param("tokenHash") String tokenHash,
      @Param("codeChallenge") String codeChallenge,
      @Param("now") long nowEpochMillis);
}
