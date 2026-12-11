package com.danphe.rivo.web.client.auth;

import com.danphe.rivo.common.library.base.exception.UnauthorizedException;
import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.service.api.MobileOAuthTicketService;
import com.danphe.rivo.service.api.UserService;
import com.danphe.rivo.web.client.security.JwtTokenProvider;
import com.danphe.rivo.web.client.user.UserResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client/auth/oauth/mobile")
public class GoogleMobileOAuthController {

  private final MobileOAuthTicketService tickets;
  private final UserService users;
  private final JwtTokenProvider tokenProvider;

  public GoogleMobileOAuthController(
      MobileOAuthTicketService tickets,
      @Qualifier("clientUserService") UserService users,
      JwtTokenProvider tokenProvider) {
    this.tickets = tickets;
    this.users = users;
    this.tokenProvider = tokenProvider;
  }

  @PostMapping("/exchange")
  public ResponseEntity<?> exchange(@Valid @RequestBody GoogleMobileExchangeRequest request) {
    String userId = tickets.consume(request.ticket(), request.codeVerifier());
    UserDomain user = users.findById(userId)
        .filter(candidate -> candidate.isActive() && candidate.isVerified() && !candidate.isDeleted())
        .orElseThrow(() -> new UnauthorizedException("Sign-in could not be completed. Please try again."));
    String accessToken = tokenProvider.generateAccessToken(user);
    String refreshToken = tokenProvider.generateRefreshToken(user);
    return RestResponse.ok(UserResponse.withTokens(user, accessToken, refreshToken));
  }
}
