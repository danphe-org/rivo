package com.danphe.rivo.web.client.notification;

import com.danphe.rivo.common.notification.NotificationDomain;
import java.time.LocalDateTime;

public record NotificationResponse(
    String id,
    String title,
    String body,
    String status,
    String referenceId,
    String referenceType,
    LocalDateTime createdOn
) {
  public static NotificationResponse from(NotificationDomain notification) {
    return new NotificationResponse(notification.getId(), notification.getTitle(),
        notification.getBody(), notification.getStatus(), notification.getReferenceId(),
        notification.getReferenceType(), notification.getCreatedOn());
  }
}
