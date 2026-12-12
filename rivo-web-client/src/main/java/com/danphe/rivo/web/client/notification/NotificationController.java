package com.danphe.rivo.web.client.notification;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.common.notification.NotificationFilter;
import com.danphe.rivo.service.api.NotificationService;
import com.danphe.rivo.web.client.security.ClientUserPrincipal;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/api/client/notifications")
public class NotificationController {
  private final NotificationService service;

  public NotificationController(NotificationService service) {
    this.service = service;
  }

  @PostMapping("/search")
  public ResponseEntity<?> search(
      @Valid @RequestBody NotificationFilter filter,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    return RestResponse.ok(
        service.search(principal.getUser().getId(), filter).map(NotificationResponse::from));
  }

  @PatchMapping("/{notificationId}/read")
  public ResponseEntity<?> markRead(
      @PathVariable UUID notificationId,
      @AuthenticationPrincipal ClientUserPrincipal principal) {
    service.markRead(principal.getUser().getId(), notificationId.toString());
    return RestResponse.ok(null);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<?> handleInvalidId(MethodArgumentTypeMismatchException exception) {
    return RestResponse.error(new AppException(exception.getName() + " must be a UUID"));
  }
}
