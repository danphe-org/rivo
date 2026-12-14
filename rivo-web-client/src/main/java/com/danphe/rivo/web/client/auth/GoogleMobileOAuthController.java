package com.danphe.rivo.web.client.auth;

import com.danphe.rivo.web.client.security.ClientAuthSessions;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client/auth/oauth/mobile")
public class GoogleMobileOAuthController {

  private final ClientAuthSessions sessions;

  public GoogleMobileOAuthController(ClientAuthSessions sessions) {
    this.sessions = sessions;
  }

  @PostMapping("/exchange")
  public ResponseEntity<?> exchange(@Valid @RequestBody GoogleMobileExchangeRequest request) {
    return sessions.exchangeMobileTicket(request.ticket(), request.codeVerifier());
  }
}
