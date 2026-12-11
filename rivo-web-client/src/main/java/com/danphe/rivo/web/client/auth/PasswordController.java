package com.danphe.rivo.web.client.auth;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.service.api.ClientPasswordService;
import com.danphe.rivo.web.client.security.ClientUserPrincipal;
import com.danphe.rivo.web.client.security.JwtTokenProvider;
import com.danphe.rivo.web.client.security.MdcSetupFilter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client/auth/password")
public class PasswordController {

  private final ClientPasswordService passwords;
  private final JwtTokenProvider jwt;
  private final MdcSetupFilter session;

  public PasswordController(ClientPasswordService passwords, JwtTokenProvider jwt, MdcSetupFilter session) {
    this.passwords = passwords;
    this.jwt = jwt;
    this.session = session;
  }

  @PostMapping("/reset-code")
  public ResponseEntity<?> requestCode(@Valid @RequestBody PasswordResetCodeRequest request) {
    try {
      passwords.requestReset(request.email());
    } catch (AppException handled) {
      // Keep the same response for an unknown address, cooldown, or delivery failure.
    }
    return RestResponse.ok(null);
  }

  @PostMapping("/reset")
  public ResponseEntity<?> reset(@Valid @RequestBody PasswordResetRequest request, HttpServletResponse response) {
    if (!passwords.reset(request.email(), request.code(), request.newPassword())) {
      throw new AppException("Invalid or expired reset code. Request a new code if needed.");
    }
    return signedOut(response);
  }

  @PostMapping("/change")
  public ResponseEntity<?> change(
      @Valid @RequestBody PasswordChangeRequest request,
      @AuthenticationPrincipal ClientUserPrincipal principal,
      HttpServletResponse response) {
    passwords.change(principal.getUser().getId(), request.currentPassword(), request.newPassword());
    return signedOut(response);
  }

  private ResponseEntity<?> signedOut(HttpServletResponse response) {
    response.addHeader(HttpHeaders.SET_COOKIE, jwt.clearAccessTokenCookie().toString());
    response.addHeader(HttpHeaders.SET_COOKIE, jwt.clearRefreshTokenCookie().toString());
    response.addHeader(HttpHeaders.SET_COOKIE, session.clearSessionCookie().toString());
    return RestResponse.ok(null);
  }
}
