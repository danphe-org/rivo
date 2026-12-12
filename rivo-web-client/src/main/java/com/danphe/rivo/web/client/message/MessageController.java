package com.danphe.rivo.web.client.message;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.common.message.ChatMessageDomain;
import com.danphe.rivo.service.api.MessageService;
import com.danphe.rivo.web.client.security.ClientUserPrincipal;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/api/client/messages")
public class MessageController {
  private final MessageService service;

  public MessageController(MessageService service) {
    this.service = service;
  }

  @PostMapping("/conversations/search")
  public ResponseEntity<?> conversations(
      @Valid @RequestBody ConversationSearchRequest request,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    var page = service.findConversations(principal.getUser().getId(),
        request.before() == null ? null : request.before().at(),
        request.before() == null ? null : request.before().id().toString(), request.limit());
    return RestResponse.ok(
        MessageConversationPageResponse.from(page.conversations(), page.hasMore()));
  }

  @PostMapping("/{matchId}/search")
  public ResponseEntity<?> search(
      @PathVariable UUID matchId,
      @Valid @RequestBody MessageSearchRequest request,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    var page = service.searchMessages(matchId.toString(), principal.getUser().getId(),
        request.before() == null ? null : request.before().at(),
        request.before() == null ? null : request.before().id().toString(),
        request.after() == null ? null : request.after().at(),
        request.after() == null ? null : request.after().id().toString(), request.limit());
    return RestResponse.ok(MessagePageResponse.from(page.messages(), page.hasMore()));
  }

  @PostMapping("/{matchId}")
  public ResponseEntity<?> send(
      @PathVariable UUID matchId,
      @Valid @RequestBody SendMessageRequest request,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    var message = service.sendMessage(
        matchId.toString(), principal.getUser().getId(), request.content());
    message.setSenderName(principal.getUser().getName());
    return RestResponse.ok(ChatMessageResponse.from(message));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<?> handleInvalidId(MethodArgumentTypeMismatchException exception) {
    return RestResponse.error(new AppException(exception.getName() + " must be a UUID"));
  }
}
