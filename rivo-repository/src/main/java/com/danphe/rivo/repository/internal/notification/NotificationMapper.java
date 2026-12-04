package com.danphe.rivo.repository.internal.notification;

import com.danphe.rivo.common.notification.NotificationDomain;
import com.danphe.rivo.common.notification.NotificationFilter;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface NotificationMapper {
  void insert(NotificationDomain notification);

  List<NotificationDomain> search(
      @Param("clientUserId") String clientUserId, @Param("filter") NotificationFilter filter);

  int count(@Param("clientUserId") String clientUserId, @Param("filter") NotificationFilter filter);

  boolean exists(@Param("clientUserId") String clientUserId, @Param("id") String id);

  void markRead(@Param("clientUserId") String clientUserId, @Param("id") String id);
}
