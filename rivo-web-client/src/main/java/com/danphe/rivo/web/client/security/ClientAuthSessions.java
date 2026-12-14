package com.danphe.rivo.web.client.security;

import com.danphe.rivo.common.library.base.exception.UnauthorizedException;
import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.common.otp.OtpVerificationRejectedException;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.service.api.ClientUserService;
import com.danphe.rivo.service.api.MobileOAuthTicketService;
import com.danphe.rivo.web.client.user.UserResponse;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ClientAuthSessions {

  record GoogleSignIn(String ticket, List<String> cookies) {}

  private record Tokens(String access, String refresh) {}

  private final ClientUserService users;
  private final MobileOAuthTicketService tickets;
  private final JwtTokenProvider jwt;

  public ClientAuthSessions(ClientUserService users, MobileOAuthTicketService tickets, JwtTokenProvider jwt) {
    this.users = users;
    this.tickets = tickets;
    this.jwt = jwt;
  }

  @Transactional(noRollbackFor = OtpVerificationRejectedException.class)
  public ResponseEntity<?> verifyRegistration(String email, String code) {
    return withCookies(users.verifyRegistration(email, code));
  }

  @Transactional
  public ResponseEntity<?> exchangeMobileTicket(String ticket, String verifier) {
    String userId = tickets.consume(ticket, verifier);
    UserDomain user = users.findById(userId)
        .filter(account -> account.isActive() && account.isVerified() && !account.isDeleted())
        .orElseThrow(() -> new UnauthorizedException("Sign-in could not be completed. Please try again."));
    Tokens tokens = issue(user);
    return RestResponse.ok(UserResponse.withTokens(user, tokens.access(), tokens.refresh()));
  }

  @Transactional
  public GoogleSignIn signInWithGoogle(String subject, String email, String name, String mobileChallenge) {
    UserDomain user = users.signInWithGoogle(subject, email, name);
    if (mobileChallenge != null) {
      return new GoogleSignIn(tickets.issue(user.getId(), mobileChallenge), List.of());
    }
    return new GoogleSignIn(null, cookies(issue(user)));
  }

  public ResponseEntity<?> withCookies(UserDomain user) {
    Tokens tokens = issue(user);
    var response = RestResponse.ok(UserResponse.withTokens(user, tokens.access(), tokens.refresh()));
    HttpHeaders headers = new HttpHeaders();
    headers.addAll(response.getHeaders());
    headers.addAll(HttpHeaders.SET_COOKIE, cookies(tokens));
    return new ResponseEntity<>(response.getBody(), headers, response.getStatusCode());
  }

  private Tokens issue(UserDomain user) {
    return new Tokens(jwt.generateAccessToken(user), jwt.generateRefreshToken(user));
  }

  private List<String> cookies(Tokens tokens) {
    return List.of(jwt.accessTokenCookie(tokens.access()).toString(), jwt.refreshTokenCookie(tokens.refresh()).toString());
  }
}
