package com.danphe.rivo.common.notification;

import com.danphe.rivo.common.library.base.service.api.AbstractDomain;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationDomain extends AbstractDomain {
  private String clientUserId;
  private String title;
  private String body;
  private String status;
  private String referenceId;
  private String referenceType;
}
