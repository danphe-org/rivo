package com.danphe.rivo.service.api;

public interface MobileOAuthTicketService {
  String issue(String userId, String codeChallenge);

  String consume(String ticket, String codeVerifier);
}
