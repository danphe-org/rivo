package com.danphe.rivo.web.client.security;

import com.danphe.rivo.common.library.base.exception.AppException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

final class GoogleOAuthLoginHandler implements AuthenticationSuccessHandler, AuthenticationFailureHandler {

  private static final Logger log = LoggerFactory.getLogger(GoogleOAuthLoginHandler.class);

  private final ClientAuthSessions sessions;
  private final URI frontendUrl;
  private final URI mobileRedirectUri;

  GoogleOAuthLoginHandler(
      ClientAuthSessions sessions,
      URI frontendUrl,
      URI mobileRedirectUri) {
    this.sessions = sessions;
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

    ClientAuthSessions.GoogleSignIn signIn;
    try {
      signIn = sessions.signInWithGoogle(subject, email.trim().toLowerCase(Locale.ROOT),
          profileName(identity.getFullName()), mobileContext == null ? null : mobileContext.codeChallenge());
    } catch (AppException failure) {
      redirect(response, mobileContext,
          "409".equals(failure.getExceptionType().getCode()) ? "account_exists" : "failed", null);
      return;
    } catch (DuplicateKeyException concurrentRegistration) {
      redirect(response, mobileContext, "failed", null);
      return;
    } catch (RuntimeException failure) {
      log.error("Could not prepare the Google sign-in session", failure);
      redirect(response, mobileContext, "failed", null);
      return;
    }
    signIn.cookies().forEach(cookie -> response.addHeader(HttpHeaders.SET_COOKIE, cookie));
    redirect(response, mobileContext, "success", signIn.ticket());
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
