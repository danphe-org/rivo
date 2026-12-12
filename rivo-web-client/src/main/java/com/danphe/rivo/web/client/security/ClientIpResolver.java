package com.danphe.rivo.web.client.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ClientIpResolver {

  private final Set<String> trustedProxies;

  public ClientIpResolver(
      @Value("${rivo.security.trusted-proxies:}") String trustedProxyAddresses) {
    trustedProxies = new HashSet<>(Arrays.stream(trustedProxyAddresses.split(","))
        .map(String::trim)
        .filter(address -> !address.isEmpty())
        .toList());
  }

  public String resolve(HttpServletRequest request) {
    String peer = request.getRemoteAddr();
    if (!trustedProxies.contains(peer)) return peer;
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded == null || forwarded.isBlank()) return peer;
    String[] addresses = forwarded.split(",");
    for (int index = addresses.length - 1; index >= 0; index--) {
      String candidate = addresses[index].trim();
      if (!candidate.isEmpty() && !trustedProxies.contains(candidate)) return candidate;
    }
    return peer;
  }
}
