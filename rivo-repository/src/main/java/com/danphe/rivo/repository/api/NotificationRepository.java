package com.danphe.rivo.repository.api;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.notification.NotificationDomain;
import com.danphe.rivo.common.notification.NotificationFilter;

public interface NotificationRepository {
  void insert(NotificationDomain notification);

  Page<NotificationDomain> search(String clientUserId, NotificationFilter filter);

  boolean exists(String clientUserId, String id);

  void markRead(String clientUserId, String id);
}
