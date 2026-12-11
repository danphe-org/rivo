package com.danphe.rivo.web.client.security;

import com.danphe.rivo.service.api.ClientUserService;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.NullSecurityContextRepository;

@Configuration
@ConditionalOnProperty(name = "rivo.oauth.google.enabled", havingValue = "true")
public class GoogleOAuthConfig {

  private static final String OAUTH_PATH = "/api/client/auth/oauth";

  @Bean
  @Order(1)
  public SecurityFilterChain googleOAuthChain(
      HttpSecurity http,
      ClientUserService users,
      JwtTokenProvider tokens,
      com.danphe.rivo.service.api.MobileOAuthTicketService mobileTickets,
      @Value("${rivo.oauth.google.client-id}") String clientId,
      @Value("${rivo.oauth.google.client-secret}") String clientSecret,
      @Value("${rivo.oauth.google.callback-url}") URI callbackUrl,
      @Value("${rivo.oauth.google.frontend-url}") URI frontendUrl,
      @Value("${rivo.oauth.google.mobile-redirect-uri:rivo://oauth/callback}") URI mobileRedirectUri)
      throws Exception {
    ClientRegistration google = CommonOAuth2Provider.GOOGLE.getBuilder("google")
        .clientId(clientId)
        .clientSecret(clientSecret)
        .issuerUri("https://accounts.google.com")
        .redirectUri(callbackUrl.toASCIIString())
        .scope("openid", "email", "profile")
        .clientSettings(ClientRegistration.ClientSettings.builder().requireProofKey(true).build())
        .build();
    ClientRegistrationRepository registrations = new InMemoryClientRegistrationRepository(google);
    var authorizationRequestResolver = new MobileOAuthAuthorizationRequestResolver(
        registrations, OAUTH_PATH + "/authorize");
    GoogleOAuthLoginHandler handler = new GoogleOAuthLoginHandler(
        users, tokens, mobileTickets, frontendUrl, mobileRedirectUri);

    http.securityMatcher(OAUTH_PATH + "/**")
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
        .securityContext(context -> context.securityContextRepository(new NullSecurityContextRepository()))
        .requestCache(AbstractHttpConfigurer::disable)
        .oauth2Login(login -> login
            .clientRegistrationRepository(registrations)
            .authorizedClientRepository(new HttpSessionOAuth2AuthorizedClientRepository())
            .authorizationEndpoint(endpoint -> endpoint
                .baseUri(OAUTH_PATH + "/authorize")
                .authorizationRequestResolver(authorizationRequestResolver))
            .redirectionEndpoint(endpoint -> endpoint.baseUri(OAUTH_PATH + "/callback/*"))
            .successHandler(handler)
            .failureHandler(handler));
    return http.build();
  }
}
