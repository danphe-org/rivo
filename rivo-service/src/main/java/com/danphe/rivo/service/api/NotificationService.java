package com.danphe.rivo.service.api;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.notification.NotificationDomain;
import com.danphe.rivo.common.notification.NotificationFilter;

public interface NotificationService {
  Page<NotificationDomain> search(String clientUserId, NotificationFilter filter);

  void markRead(String clientUserId, String notificationId);
}
