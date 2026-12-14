package com.danphe.rivo.web.client.security;

import com.danphe.rivo.common.config.EnvConfigProvider;
import com.danphe.rivo.common.user.UserDomain;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

  public static final String ACCESS_TOKEN_COOKIE = "access_token";
  public static final String REFRESH_TOKEN_COOKIE = "refresh_token";

  private final EnvConfigProvider envConfig;

  @Value("${jwt.access-token.expiry-ms:900000}")
  private long accessTokenExpiryMs;

  @Value("${jwt.refresh-token.expiry-ms:604800000}")
  private long refreshTokenExpiryMs;

  @Value("${jwt.cookie.secure:false}")
  private boolean cookieSecure;

  public JwtTokenProvider(EnvConfigProvider envConfig) {
    this.envConfig = envConfig;
  }

  @PostConstruct
  void validateConfiguration() {
    signingKey();
    if (accessTokenExpiryMs <= 0 || refreshTokenExpiryMs <= 0) {
      throw new IllegalStateException("JWT access and refresh token lifetimes must be positive");
    }
  }

  public String generateAccessToken(UserDomain user) {
    return buildToken(user, accessTokenExpiryMs, "access");
  }

  public String generateRefreshToken(UserDomain user) {
    return buildToken(user, refreshTokenExpiryMs, "refresh");
  }

  public Optional<SessionToken> readAccessToken(String token) {
    return readToken(token, "access");
  }

  public Optional<SessionToken> readRefreshToken(String token) {
    return readToken(token, "refresh");
  }

  private Optional<SessionToken> readToken(String token, String expectedType) {
    try {
      var claims = Jwts.parser().verifyWith(signingKey()).build().parseSignedClaims(token).getPayload();
      String type = claims.get("tokenType", String.class);
      Long version = claims.get("credentialVersion", Long.class);
      String userId = java.util.UUID.fromString(claims.getSubject()).toString();
      if (type == null && version == null) {
        return Optional.of(new SessionToken(userId, 0));
      }
      if (!expectedType.equals(type) || version == null || version < 0) return Optional.empty();
      return Optional.of(new SessionToken(userId, version));
    } catch (JwtException | IllegalArgumentException | NullPointerException invalidToken) {
      return Optional.empty();
    }
  }

  public record SessionToken(String userId, long credentialVersion) {
    public boolean matches(UserDomain user) {
      return user.isActive() && user.isVerified() && !user.isDeleted()
          && credentialVersion == user.getCredentialVersion();
    }
  }

  public ResponseCookie accessTokenCookie(String token) {
    return cookie(ACCESS_TOKEN_COOKIE, token, Duration.ofMillis(accessTokenExpiryMs));
  }

  public ResponseCookie refreshTokenCookie(String token) {
    return cookie(REFRESH_TOKEN_COOKIE, token, Duration.ofMillis(refreshTokenExpiryMs));
  }

  public ResponseCookie clearAccessTokenCookie() {
    return cookie(ACCESS_TOKEN_COOKIE, "", Duration.ZERO);
  }

  public ResponseCookie clearRefreshTokenCookie() {
    return cookie(REFRESH_TOKEN_COOKIE, "", Duration.ZERO);
  }

  private String buildToken(UserDomain user, long expiryMs, String type) {
    return Jwts.builder()
        .subject(user.getId())
        .claim("tokenType", type)
        .claim("credentialVersion", user.getCredentialVersion())
        .id(java.util.UUID.randomUUID().toString())
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + expiryMs))
        .signWith(signingKey())
        .compact();
  }

  private ResponseCookie cookie(String name, String value, Duration maxAge) {
    return ResponseCookie.from(name, value)
        .httpOnly(true)
        .secure(cookieSecure)
        .path("/")
        .maxAge(maxAge)
        .sameSite(cookieSecure ? "None" : "Lax")
        .build();
  }

  private SecretKey signingKey() {
    String secret = envConfig.get("JWT_SECRET");
    if (secret == null || secret.isBlank()) {
      throw new IllegalStateException("Required config property 'JWT_SECRET' is missing from .env");
    }
    try {
      return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    } catch (DecodingException | WeakKeyException notUsableAsBase64) {
      try {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
      } catch (WeakKeyException weakKey) {
        throw new IllegalStateException("JWT_SECRET must provide at least 32 bytes of signing key material", weakKey);
      }
    }
  }
}
