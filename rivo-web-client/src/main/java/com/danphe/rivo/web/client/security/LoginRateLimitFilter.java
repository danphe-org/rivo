package com.danphe.rivo.web.client.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

  private static final String LOGIN_PATH = "/api/client/auth/login";
  private static final Set<String> PASSWORD_PATHS = Set.of(
      "/api/client/auth/password/reset-code",
      "/api/client/auth/password/reset",
      "/api/client/auth/password/change",
      "/api/client/auth/oauth/mobile/exchange",
      "/api/client/users/me/delete-account",
      "/api/client/account-deletion");
  private static final int MAX_ATTEMPTS = 5;
  private static final Duration REFILL_PERIOD = Duration.ofMinutes(1);

  private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getServletPath();
    return !"POST".equals(request.getMethod()) || (!LOGIN_PATH.equals(path) && !PASSWORD_PATHS.contains(path));
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String path = request.getServletPath();
    String ip = LOGIN_PATH.equals(path) ? resolveClientIp(request) : request.getRemoteAddr();
    Bucket bucket = buckets.computeIfAbsent(path + ":" + ip, this::newBucket);
    if (bucket.tryConsume(1)) {
      chain.doFilter(request, response);
    } else {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
      response.getWriter().write(
          "{\"code\":\"429\",\"message\":\"Too many attempts. Please try again in 1 minute.\"}");
    }
  }

  private Bucket newBucket(String ip) {
    return Bucket.builder()
        .addLimit(Bandwidth.classic(MAX_ATTEMPTS, Refill.intervally(MAX_ATTEMPTS, REFILL_PERIOD)))
        .build();
  }

  private String resolveClientIp(HttpServletRequest request) {
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
      return forwarded.split(",")[0].trim();
    }
    return request.getRemoteAddr();
  }
}
