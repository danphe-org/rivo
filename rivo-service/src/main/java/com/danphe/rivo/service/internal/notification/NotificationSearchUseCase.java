package com.danphe.rivo.service.internal.notification;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.notification.NotificationDomain;
import com.danphe.rivo.common.notification.NotificationFilter;
import com.danphe.rivo.repository.api.NotificationRepository;

class NotificationSearchUseCase
    implements UseCase<NotificationSearchUseCase.Request, Page<NotificationDomain>> {
  record Request(String clientUserId, NotificationFilter filter) {}

  private final NotificationRepository repository;

  NotificationSearchUseCase(NotificationRepository repository) {
    this.repository = repository;
  }

  @Override
  public Page<NotificationDomain> execute(Request request) {
    validate(request);
    return repository.search(request.clientUserId(), request.filter());
  }

  private void validate(Request request) {}
}
