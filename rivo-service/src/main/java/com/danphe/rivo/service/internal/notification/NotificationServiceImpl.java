package com.danphe.rivo.service.internal.notification;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.notification.NotificationDomain;
import com.danphe.rivo.common.notification.NotificationFilter;
import com.danphe.rivo.repository.api.NotificationRepository;
import com.danphe.rivo.service.api.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {
  private final NotificationRepository repository;

  public NotificationServiceImpl(NotificationRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional(readOnly = true)
  public Page<NotificationDomain> search(String clientUserId, NotificationFilter filter) {
    return new NotificationSearchUseCase(repository)
        .execute(new NotificationSearchUseCase.Request(clientUserId, filter));
  }

  @Override
  @Transactional
  public void markRead(String clientUserId, String notificationId) {
    new NotificationMarkReadUseCase(repository)
        .execute(new NotificationMarkReadUseCase.Request(clientUserId, notificationId));
  }
}
