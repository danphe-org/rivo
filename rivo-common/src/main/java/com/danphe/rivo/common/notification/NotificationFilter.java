package com.danphe.rivo.common.notification;

import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationFilter extends AbstractFilter {
  private boolean unreadOnly;
}
