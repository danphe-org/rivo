package com.danphe.rivo.service.internal.oauth;

import com.danphe.rivo.common.library.base.exception.UnauthorizedException;
import com.danphe.rivo.repository.api.MobileOAuthTicketRepository;
import com.danphe.rivo.service.api.MobileOAuthTicketService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MobileOAuthTicketServiceImpl implements MobileOAuthTicketService {

  private static final long TICKET_LIFETIME_MILLIS = 120_000L;
  private static final Pattern VERIFIER_PATTERN = Pattern.compile("[A-Za-z0-9._~-]{43,128}");
  private static final SecureRandom RANDOM = new SecureRandom();

  private final MobileOAuthTicketRepository tickets;

  public MobileOAuthTicketServiceImpl(MobileOAuthTicketRepository tickets) {
    this.tickets = tickets;
  }

  @Override
  @Transactional
  public String issue(String userId, String codeChallenge) {
    if (codeChallenge == null || !codeChallenge.matches("[A-Za-z0-9_-]{43}")) {
      throw new IllegalArgumentException("Invalid PKCE challenge.");
    }
    long now = System.currentTimeMillis();
    tickets.deleteExpired(now);
    byte[] bytes = new byte[32];
    RANDOM.nextBytes(bytes);
    String ticket = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    tickets.insert(hash(ticket), userId, codeChallenge, now + TICKET_LIFETIME_MILLIS);
    return ticket;
  }

  @Override
  public String consume(String ticket, String codeVerifier) {
    if (ticket == null || !ticket.matches("[A-Za-z0-9_-]{43}")
        || codeVerifier == null || !VERIFIER_PATTERN.matcher(codeVerifier).matches()) {
      throw invalidTicket();
    }
    String challenge = Base64.getUrlEncoder().withoutPadding()
        .encodeToString(sha256(codeVerifier.getBytes(StandardCharsets.US_ASCII)));
    return tickets.consume(hash(ticket), challenge, System.currentTimeMillis())
        .orElseThrow(MobileOAuthTicketServiceImpl::invalidTicket);
  }

  private String hash(String value) {
    return HexFormat.of().formatHex(sha256(value.getBytes(StandardCharsets.US_ASCII)));
  }

  private byte[] sha256(byte[] value) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(value);
    } catch (Exception unavailable) {
      throw new IllegalStateException("SHA-256 is unavailable.", unavailable);
    }
  }

  private static UnauthorizedException invalidTicket() {
    return new UnauthorizedException("The sign-in link is invalid or expired. Please try again.");
  }
}
