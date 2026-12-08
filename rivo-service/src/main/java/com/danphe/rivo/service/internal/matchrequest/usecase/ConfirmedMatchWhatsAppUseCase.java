package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.repository.api.OpponentMatchRepository;
import com.danphe.rivo.service.api.OpponentMatchService.WhatsAppHandoff;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class ConfirmedMatchWhatsAppUseCase
    implements UseCase<ConfirmedMatchWhatsAppUseCase.Request, WhatsAppHandoff> {

  public record Request(String requestId, String actorId, boolean includeLink) {}

  private static final String DRAFT =
      "Hi! I accepted your request to play on Rivo. Our match is confirmed. See you there!";

  private final OpponentMatchRepository opponents;

  public ConfirmedMatchWhatsAppUseCase(OpponentMatchRepository opponents) {
    this.opponents = opponents;
  }

  @Override
  public WhatsAppHandoff execute(Request request) {
    validate(request);
    return opponents.findConsentingOpponentPhone(request.requestId(), request.actorId())
        .map(phone -> new WhatsAppHandoff(true, request.includeLink() ? createLink(phone) : null))
        .orElseGet(() -> new WhatsAppHandoff(false, null));
  }

  private void validate(Request request) {
    var match = opponents.findMatch(request.requestId())
        .orElseThrow(() -> new NotFoundException("Confirmed match not found"));
    if (!request.actorId().equals(match.getRequesterId())) {
      throw new ForbiddenException("Only the match creator can open this WhatsApp draft");
    }
  }

  private String createLink(String phone) {
    String text = URLEncoder.encode(DRAFT, StandardCharsets.UTF_8).replace("+", "%20");
    return "https://wa.me/" + phone.substring(1) + "?text=" + text;
  }
}
