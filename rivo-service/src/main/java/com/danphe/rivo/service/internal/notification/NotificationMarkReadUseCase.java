package com.danphe.rivo.service.internal.notification;

import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.repository.api.NotificationRepository;

class NotificationMarkReadUseCase implements UseCase<NotificationMarkReadUseCase.Request, Void> {
  record Request(String clientUserId, String notificationId) {}

  private final NotificationRepository repository;

  NotificationMarkReadUseCase(NotificationRepository repository) {
    this.repository = repository;
  }

  @Override
  public Void execute(Request request) {
    validate(request);
    repository.markRead(request.clientUserId(), request.notificationId());
    return null;
  }

  private void validate(Request request) {
    if (!repository.exists(request.clientUserId(), request.notificationId())) {
      throw new NotFoundException("Notification not found");
    }
  }
}
