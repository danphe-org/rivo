package com.danphe.rivo.web.client.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.regex.Pattern;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

final class MobileOAuthAuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {

  private static final String SESSION_KEY_PREFIX = "rivo.oauth.mobile.";
  private static final Pattern STATE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{43,128}");
  private static final Pattern CHALLENGE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{43}");

  private final OAuth2AuthorizationRequestResolver delegate;

  MobileOAuthAuthorizationRequestResolver(
      ClientRegistrationRepository registrations, String authorizationRequestBaseUri) {
    delegate = new DefaultOAuth2AuthorizationRequestResolver(
        registrations, authorizationRequestBaseUri);
  }

  @Override
  public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
    return storeMobileContext(request, delegate.resolve(request));
  }

  @Override
  public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
    return storeMobileContext(request, delegate.resolve(request, clientRegistrationId));
  }

  private OAuth2AuthorizationRequest storeMobileContext(
      HttpServletRequest request, OAuth2AuthorizationRequest authorizationRequest) {
    String mobile = request.getParameter("mobile");
    if (mobile == null) return authorizationRequest;
    if (authorizationRequest == null || !"true".equals(mobile)) throw invalidRequest();

    String appState = request.getParameter("app_state");
    String challenge = request.getParameter("code_challenge");
    String method = request.getParameter("code_challenge_method");
    if (appState == null || !STATE_PATTERN.matcher(appState).matches()
        || challenge == null || !CHALLENGE_PATTERN.matcher(challenge).matches()
        || !"S256".equals(method)) {
      throw invalidRequest();
    }

    request.getSession(true).setAttribute(
        SESSION_KEY_PREFIX + authorizationRequest.getState(),
        new MobileOAuthContext(appState, challenge));
    return authorizationRequest;
  }

  static MobileOAuthContext takeContext(HttpServletRequest request) {
    String state = request.getParameter("state");
    if (state == null || state.isBlank()) return null;
    var session = request.getSession(false);
    if (session == null) return null;
    Object value = session.getAttribute(SESSION_KEY_PREFIX + state);
    session.removeAttribute(SESSION_KEY_PREFIX + state);
    return value instanceof MobileOAuthContext context ? context : null;
  }

  private OAuth2AuthenticationException invalidRequest() {
    return new OAuth2AuthenticationException(new OAuth2Error("invalid_request"));
  }
}
