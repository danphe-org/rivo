package com.danphe.rivo.web.client.security;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.service.api.ClientUserService;
import com.danphe.rivo.service.api.MobileOAuthTicketService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

final class GoogleOAuthLoginHandler implements AuthenticationSuccessHandler, AuthenticationFailureHandler {

  private final ClientUserService users;
  private final JwtTokenProvider tokens;
  private final MobileOAuthTicketService mobileTickets;
  private final URI frontendUrl;
  private final URI mobileRedirectUri;

  GoogleOAuthLoginHandler(
      ClientUserService users,
      JwtTokenProvider tokens,
      MobileOAuthTicketService mobileTickets,
      URI frontendUrl,
      URI mobileRedirectUri) {
    this.users = users;
    this.tokens = tokens;
    this.mobileTickets = mobileTickets;
    this.frontendUrl = frontendUrl;
    this.mobileRedirectUri = mobileRedirectUri;
  }

  @Override
  public void onAuthenticationSuccess(
      HttpServletRequest request, HttpServletResponse response, Authentication authentication)
      throws IOException {
    MobileOAuthContext mobileContext = MobileOAuthAuthorizationRequestResolver.takeContext(request);
    clearSession(request);
    if (!(authentication.getPrincipal() instanceof OidcUser principal)) {
      redirect(response, mobileContext, "failed", null);
      return;
    }
    var identity = principal.getIdToken();
    String email = identity.getEmail();
    String subject = identity.getSubject();
    String hostedDomain = identity.getClaimAsString("hd");
    if (!Boolean.TRUE.equals(identity.getEmailVerified()) || email == null || email.isBlank()
        || subject == null || subject.isBlank() || subject.length() > 255
        || (!email.toLowerCase(Locale.ROOT).endsWith("@gmail.com")
            && (hostedDomain == null || hostedDomain.isBlank()))) {
      redirect(response, mobileContext, "email_unverified", null);
      return;
    }

    UserDomain user;
    try {
      user = users.signInWithGoogle(subject, email.trim().toLowerCase(Locale.ROOT),
          profileName(identity.getFullName()));
    } catch (AppException failure) {
      redirect(response, mobileContext,
          "409".equals(failure.getExceptionType().getCode()) ? "account_exists" : "failed", null);
      return;
    } catch (DuplicateKeyException concurrentRegistration) {
      redirect(response, mobileContext, "failed", null);
      return;
    }
    if (mobileContext != null) {
      try {
        String ticket = mobileTickets.issue(user.getId(), mobileContext.codeChallenge());
        redirect(response, mobileContext, "success", ticket);
      } catch (RuntimeException failure) {
        redirect(response, mobileContext, "failed", null);
      }
      return;
    }
    response.addHeader(HttpHeaders.SET_COOKIE, tokens.accessTokenCookie(tokens.generateAccessToken(user)).toString());
    response.addHeader(HttpHeaders.SET_COOKIE, tokens.refreshTokenCookie(tokens.generateRefreshToken(user)).toString());
    redirect(response, null, "success", null);
  }

  @Override
  public void onAuthenticationFailure(
      HttpServletRequest request, HttpServletResponse response, AuthenticationException failure)
      throws IOException {
    MobileOAuthContext mobileContext = MobileOAuthAuthorizationRequestResolver.takeContext(request);
    clearSession(request);
    redirect(response, mobileContext, "failed", null);
  }

  private String profileName(String name) {
    String trimmed = name == null ? "" : name.trim();
    if (trimmed.length() < 2) {
      return "Player";
    }
    return trimmed.substring(0, trimmed.offsetByCodePoints(0,
        Math.min(50, trimmed.codePointCount(0, trimmed.length()))));
  }

  private void clearSession(HttpServletRequest request) {
    var session = request.getSession(false);
    if (session != null) {
      session.invalidate();
    }
  }

  private void redirect(
      HttpServletResponse response, MobileOAuthContext mobileContext, String outcome, String ticket)
      throws IOException {
    var builder = UriComponentsBuilder.fromUri(mobileContext == null ? frontendUrl : mobileRedirectUri)
        .replaceQueryParam("oauth", outcome);
    if (mobileContext != null) {
      builder.replaceQueryParam("state", mobileContext.appState());
      if (ticket != null) builder.replaceQueryParam("ticket", ticket);
    }
    response.sendRedirect(builder.build().toUriString());
  }
}
