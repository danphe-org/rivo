package com.danphe.rivo.common.matchrequest;

import com.danphe.rivo.common.library.base.service.api.AbstractDomain;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchRequestResponseDomain extends AbstractDomain {
  private String matchRequestId;
  private String responderId;
  private String responderName;
}
