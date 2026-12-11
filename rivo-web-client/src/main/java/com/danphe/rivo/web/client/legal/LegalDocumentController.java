package com.danphe.rivo.web.client.legal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

@RestController
public class LegalDocumentController {

  private final String privacyPolicy;
  private final String terms;

  public LegalDocumentController(@Value("${RIVO_PRIVACY_EMAIL:}") String privacyEmail) throws IOException {
    String email = privacyEmail.trim();
    String contact = email.isEmpty()
        ? ""
        : "<p>For privacy requests or questions about these documents, email "
            + "<a href=\"mailto:" + HtmlUtils.htmlEscape(email) + "\">"
            + HtmlUtils.htmlEscape(email) + "</a>.</p>";
    privacyPolicy = readPage("privacy-policy.html", contact);
    terms = readPage("terms.html", contact);
  }

  @GetMapping(value = "/api/client/privacy-policy", produces = MediaType.TEXT_HTML_VALUE)
  public ResponseEntity<String> privacyPolicy() {
    return document(privacyPolicy);
  }

  @GetMapping(value = "/api/client/terms", produces = MediaType.TEXT_HTML_VALUE)
  public ResponseEntity<String> terms() {
    return document(terms);
  }

  private static String readPage(String file, String contact) throws IOException {
    return new ClassPathResource("legal/" + file)
        .getContentAsString(StandardCharsets.UTF_8)
        .replace("<!-- RIVO_CONTACT -->", contact);
  }

  private static ResponseEntity<String> document(String body) {
    return ResponseEntity.ok()
        .contentType(new MediaType("text", "html", StandardCharsets.UTF_8))
        .header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; frame-ancestors 'none'")
        .header("Referrer-Policy", "no-referrer")
        .body(body);
  }
}
