package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.matchrequest.CostSharingRule;
import com.danphe.rivo.common.matchrequest.MatchRequestType;

final class MatchRequestCostSharingValidator {

  private MatchRequestCostSharingValidator() {}

  static void validate(CostSharingRule rule, MatchRequestType type) {
    if (rule == CostSharingRule.LOSING_SIDE_PAYS && type != MatchRequestType.OPPONENT) {
      throw new AppException("Loser pays is only available for opponent challenges");
    }
  }
}
