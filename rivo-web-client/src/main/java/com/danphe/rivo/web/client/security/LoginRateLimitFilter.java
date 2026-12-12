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
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

  private static final String LOGIN_PATH = "/api/client/auth/login";
  private static final Set<String> SENSITIVE_PATHS = Set.of(
      "/api/client/auth/register",
      "/api/client/users/register",
      "/api/client/auth/verify-otp",
      "/api/client/auth/resend-otp",
      "/api/client/auth/refresh",
      "/api/client/auth/password/reset-code",
      "/api/client/auth/password/reset",
      "/api/client/auth/password/change",
      "/api/client/auth/oauth/mobile/exchange",
      "/api/client/users/me/delete-account",
      "/api/client/account-deletion");
  private static final int SENSITIVE_ATTEMPTS = 5;
  private static final Duration REFILL_PERIOD = Duration.ofMinutes(1);
  private static final long BUCKET_IDLE_MILLIS = Duration.ofMinutes(2).toMillis();
  private static final int MAX_BUCKETS = 20000;

  private final Map<String, RateLimitBucket> buckets = new ConcurrentHashMap<>();
  private final ClientIpResolver clientIpResolver;
  private final int apiRequestsPerMinute;

  public LoginRateLimitFilter(
      ClientIpResolver clientIpResolver,
      @Value("${rivo.security.api-requests-per-minute:1200}") int apiRequestsPerMinute) {
    this.clientIpResolver = clientIpResolver;
    this.apiRequestsPerMinute = Math.max(1, apiRequestsPerMinute);
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return "OPTIONS".equals(request.getMethod())
        || !request.getServletPath().startsWith("/api/client/");
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String path = request.getServletPath();
    String ip = clientIpResolver.resolve(request);
    boolean overGeneralLimit = !findBucket(
        "api:" + ip, Math.min(120, apiRequestsPerMinute), apiRequestsPerMinute)
        .bucket().tryConsume(1);
    boolean overSensitiveLimit = "POST".equals(request.getMethod())
        && (LOGIN_PATH.equals(path) || SENSITIVE_PATHS.contains(path))
        && !findBucket("sensitive:" + path + ":" + ip,
            SENSITIVE_ATTEMPTS, SENSITIVE_ATTEMPTS)
            .bucket().tryConsume(1);
    if (overGeneralLimit || overSensitiveLimit) {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
      response.getWriter().write(
          "{\"code\":\"429\",\"message\":\"Too many attempts. Please try again in 1 minute.\"}");
      return;
    }
    chain.doFilter(request, response);
  }

  private RateLimitBucket findBucket(String key, int capacity, int refillTokens) {
    long now = System.currentTimeMillis();
    RateLimitBucket current = buckets.get(key);
    if (current != null) {
      current.lastUsedAt().set(now);
      return current;
    }
    synchronized (buckets) {
      current = buckets.get(key);
      if (current == null) {
        buckets.entrySet().removeIf(entry -> now - entry.getValue().lastUsedAt().get() > BUCKET_IDLE_MILLIS);
        if (buckets.size() >= MAX_BUCKETS) {
          buckets.entrySet().stream()
              .min(java.util.Comparator.comparingLong(entry -> entry.getValue().lastUsedAt().get()))
              .map(Map.Entry::getKey)
              .ifPresent(buckets::remove);
        }
        current = new RateLimitBucket(newBucket(capacity, refillTokens), new AtomicLong(now));
        buckets.put(key, current);
      }
      current.lastUsedAt().set(now);
      return current;
    }
  }

  private Bucket newBucket(int capacity, int refillTokens) {
    return Bucket.builder()
        .addLimit(Bandwidth.classic(capacity, Refill.greedy(refillTokens, REFILL_PERIOD)))
        .build();
  }

  private record RateLimitBucket(Bucket bucket, AtomicLong lastUsedAt) {}
}
