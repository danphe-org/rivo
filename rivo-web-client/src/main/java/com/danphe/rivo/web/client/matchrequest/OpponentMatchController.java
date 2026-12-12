package com.danphe.rivo.web.client.matchrequest;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.common.matchrequest.MatchRequestResponseDomain;
import com.danphe.rivo.service.api.OpponentMatchService;
import com.danphe.rivo.web.client.security.ClientUserPrincipal;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/api/client/match-requests/{requestId}")
public class OpponentMatchController {
  private final OpponentMatchService service;

  public OpponentMatchController(OpponentMatchService service) {
    this.service = service;
  }

  @PostMapping("/responses")
  public ResponseEntity<?> respond(
      @PathVariable UUID requestId,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    var response = service.respond(requestId.toString(), principal.getUser().getId());
    return RestResponse.ok(OpponentResponseDto.from(response));
  }

  @PostMapping("/responses/search")
  public ResponseEntity<?> searchResponses(
      @PathVariable UUID requestId,
      @Valid @RequestBody OpponentResponseFilter filter,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    Page<MatchRequestResponseDomain> page =
        service.searchResponses(requestId.toString(), principal.getUser().getId(), filter);
    return RestResponse.ok(page.map(OpponentResponseDto::from));
  }

  @PostMapping("/responses/{responseId}/accept")
  public ResponseEntity<?> accept(
      @PathVariable UUID requestId,
      @PathVariable UUID responseId,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    var match = service.accept(requestId.toString(), responseId.toString(), principal.getUser().getId());
    return RestResponse.ok(ConfirmedMatchDto.from(match));
  }

  @GetMapping("/match")
  public ResponseEntity<?> getMatch(
      @PathVariable UUID requestId,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    var match = service.getMatch(requestId.toString(), principal.getUser().getId());
    return RestResponse.ok(ConfirmedMatchDto.from(match));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<?> handleInvalidId(MethodArgumentTypeMismatchException exception) {
    return RestResponse.error(new AppException(exception.getName() + " must be a UUID"));
  }
}
