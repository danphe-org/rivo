package com.danphe.rivo.web.client.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class RequestBodyLimitFilter extends OncePerRequestFilter {

  private static final long MAX_JSON_BODY_BYTES = 65536;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String contentType = request.getContentType();
    if (contentType != null
        && contentType.toLowerCase(Locale.ROOT).startsWith(MediaType.APPLICATION_JSON_VALUE)) {
      long contentLength = request.getContentLengthLong();
      if (contentLength < 0 || contentLength > MAX_JSON_BODY_BYTES) {
        int status = contentLength < 0
            ? HttpServletResponse.SC_LENGTH_REQUIRED
            : HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE;
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
            "{\"code\":\"" + status + "\",\"message\":\"Request body is missing a valid size or exceeds the allowed limit.\"}");
        return;
      }
    }
    chain.doFilter(request, response);
  }
}
