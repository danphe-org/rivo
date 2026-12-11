package com.danphe.rivo.web.client.user;

import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.service.api.ClientAccountDeletionService;
import com.danphe.rivo.web.client.security.ClientUserPrincipal;
import com.danphe.rivo.web.client.security.JwtTokenProvider;
import com.danphe.rivo.web.client.security.MdcSetupFilter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountDeletionController {
  private final ClientAccountDeletionService deletion;
  private final JwtTokenProvider jwt;
  private final MdcSetupFilter session;

  public AccountDeletionController(
      ClientAccountDeletionService deletion, JwtTokenProvider jwt, MdcSetupFilter session) {
    this.deletion = deletion;
    this.jwt = jwt;
    this.session = session;
  }

  public record DeletionRequest(
      @NotBlank @Size(max = 128) String currentPassword,
      @NotNull @AssertTrue Boolean confirmed) {}

  public record WebRequest(
      @NotBlank @Email @Size(max = 254) String email,
      @NotBlank @Size(max = 128) String currentPassword,
      @NotNull @AssertTrue Boolean confirmed) {}

  @PostMapping("/api/client/users/me/delete-account")
  public ResponseEntity<?> deleteSignedInAccount(
      @Valid @RequestBody DeletionRequest request,
      @AuthenticationPrincipal ClientUserPrincipal principal,
      HttpServletResponse response) {
    deletion.deleteSignedInAccount(principal.getUser().getId(), request.currentPassword());
    clearSession(response);
    return RestResponse.ok(null);
  }

  @GetMapping(value = "/api/client/account-deletion", produces = MediaType.TEXT_HTML_VALUE)
  public ResponseEntity<String> deletionPage() {
    return html(HttpStatus.OK, deletionForm(""));
  }

  @PostMapping(value = "/api/client/account-deletion", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
      produces = MediaType.TEXT_HTML_VALUE)
  public ResponseEntity<String> deleteFromWeb(
      @Valid @ModelAttribute WebRequest request, BindingResult errors, HttpServletResponse response) {
    if (errors.hasErrors() || !deletion.deleteAccountByEmail(request.email(), request.currentPassword())) {
      return html(HttpStatus.BAD_REQUEST, deletionForm(
          "<p role=alert>Check your email and password and confirm that you want to delete your account.</p>"));
    }
    clearSession(response);
    return html(HttpStatus.OK, "<h1>Rivo account deleted</h1><p>Your account and associated data have been deleted.</p>");
  }

  private void clearSession(HttpServletResponse response) {
    response.addHeader(HttpHeaders.SET_COOKIE, jwt.clearAccessTokenCookie().toString());
    response.addHeader(HttpHeaders.SET_COOKIE, jwt.clearRefreshTokenCookie().toString());
    response.addHeader(HttpHeaders.SET_COOKIE, session.clearSessionCookie().toString());
  }

  private String deletionForm(String status) {
    return """
        <h1>Delete your Rivo account</h1>
        <p>Deleting your account immediately removes your profile, match posts, responses and notifications. This is permanent.</p>
        %s
        <form method="post">
          <label>Account email <input name="email" type="email" autocomplete="username" maxlength="254" required></label>
          <label>Current password <input name="currentPassword" type="password" autocomplete="current-password" maxlength="128" required></label>
          <label class="confirmation"><input name="confirmed" type="checkbox" value="true" required> I understand that account deletion is permanent.</label>
          <button type="submit">Permanently delete my account</button>
        </form>
        """.formatted(status);
  }

  private ResponseEntity<String> html(HttpStatus status, String contents) {
    return ResponseEntity.status(status).contentType(MediaType.TEXT_HTML)
        .cacheControl(CacheControl.noStore())
        .header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; form-action 'self'; frame-ancestors 'none'")
        .header("Referrer-Policy", "no-referrer")
        .body("""
            <!doctype html>
            <html lang="en"><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Account deletion | Rivo</title>
            <style>
            body{font:1rem/1.5 system-ui,sans-serif;margin:0;padding:1.5rem;color:#121212;background:#faf7f2}
            main{max-width:32rem;margin:3rem auto} form,label{display:grid;gap:.65rem} form{gap:1.2rem}
            input,button{font:inherit;padding:.6rem} input{min-width:0} label.confirmation{display:flex;align-items:baseline}
            button{background:#fe3c01;color:#121212;border:0;border-radius:.5rem;font-weight:700}
            [role=alert]{color:#9a2210;font-weight:600}
            </style></head><body><main>%s</main></body></html>
            """.formatted(contents));
  }
}
