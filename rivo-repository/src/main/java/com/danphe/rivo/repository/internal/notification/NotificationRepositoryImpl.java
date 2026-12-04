package com.danphe.rivo.repository.internal.notification;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.notification.NotificationDomain;
import com.danphe.rivo.common.notification.NotificationFilter;
import com.danphe.rivo.repository.api.NotificationRepository;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepositoryImpl implements NotificationRepository {
  private final NotificationMapper mapper;

  public NotificationRepositoryImpl(NotificationMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public void insert(NotificationDomain notification) {
    mapper.insert(notification);
  }

  @Override
  public Page<NotificationDomain> search(String clientUserId, NotificationFilter filter) {
    return new Page<>(mapper.count(clientUserId, filter), filter.getPageSize(),
        filter.getPageNumber(), mapper.search(clientUserId, filter));
  }

  @Override
  public boolean exists(String clientUserId, String id) {
    return mapper.exists(clientUserId, id);
  }

  @Override
  public void markRead(String clientUserId, String id) {
    mapper.markRead(clientUserId, id);
  }
}
